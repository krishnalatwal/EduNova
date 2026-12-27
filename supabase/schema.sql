-- EduNova cloud phase (OPTIONAL).
-- The Android app works fully offline with Room + the seeded lesson pack and
-- needs none of this. Run this in the Supabase SQL editor only when you want
-- progress sync across devices / a real class leaderboard.
--
-- Security model (learned from Safar):
--   * lesson catalogue is public-read (it ships in the app anyway).
--   * student progress is owner-only (auth.uid()).
--   * grants AND row-level security are both required.
--   * the service_role / secret key never ships in the app.
--   * children's data: collect the minimum, never sell/share, parent consent
--     before any real deployment with minors.

create table if not exists public.lessons (
    id bigint primary key,
    grade int not null,
    subject text not null,
    title text not null,
    summary text not null,
    summary_hi text not null default '',
    content text not null,
    difficulty text not null check (difficulty in ('BEGINNER','INTERMEDIATE','ADVANCED')),
    duration_minutes int not null default 10,
    sort_order int not null default 0
);

create table if not exists public.quiz_questions (
    id bigint primary key,
    lesson_id bigint not null references public.lessons(id) on delete cascade,
    question text not null,
    options text[] not null,
    correct_index int not null,
    explanation text not null default ''
);

create table if not exists public.student_progress (
    user_id uuid not null references auth.users(id) on delete cascade,
    lesson_id bigint not null references public.lessons(id) on delete cascade,
    completed boolean not null default false,
    best_score_fraction double precision not null default 0,
    attempts int not null default 0,
    updated_at timestamptz not null default now(),
    primary key (user_id, lesson_id)
);

create table if not exists public.student_stats (
    user_id uuid primary key references auth.users(id) on delete cascade,
    display_name text not null,
    grade int not null,
    xp int not null default 0,
    streak int not null default 0,
    updated_at timestamptz not null default now()
);

create index if not exists quiz_questions_lesson_idx on public.quiz_questions(lesson_id);
create index if not exists student_progress_user_idx on public.student_progress(user_id);

alter table public.lessons enable row level security;
alter table public.quiz_questions enable row level security;
alter table public.student_progress enable row level security;
alter table public.student_stats enable row level security;

grant select on public.lessons, public.quiz_questions to anon, authenticated;
grant select, insert, update on public.student_progress, public.student_stats to authenticated;
grant all on public.lessons, public.quiz_questions,
    public.student_progress, public.student_stats to service_role;

drop policy if exists "lessons are public" on public.lessons;
create policy "lessons are public" on public.lessons for select using (true);

drop policy if exists "questions are public" on public.quiz_questions;
create policy "questions are public" on public.quiz_questions for select using (true);

drop policy if exists "own progress" on public.student_progress;
create policy "own progress" on public.student_progress
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

drop policy if exists "own stats" on public.student_stats;
create policy "own stats" on public.student_stats
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

-- Leaderboard without exposing raw rows: display name + XP only.
create or replace function public.leaderboard(p_grade int, p_limit int default 20)
returns table (display_name text, xp int)
language sql
security definer
set search_path = public
as $$
    select display_name, xp
    from public.student_stats
    where grade = p_grade
    order by xp desc
    limit p_limit;
$$;
grant execute on function public.leaderboard(int, int) to anon, authenticated;
