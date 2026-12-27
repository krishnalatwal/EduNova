package com.edunova.data

/**
 * Offline lesson pack, seeded into Room on first launch.
 * Real, self-written lesson content (NCERT-aligned topics, grades 6–8) so the
 * full learning loop works with zero network — the core promise of EduNova
 * for students with poor connectivity. More packs can be added as data,
 * without code changes.
 */
object SeedData {

    private fun lesson(
        id: Long, grade: Int, subject: String, title: String,
        summary: String, summaryHi: String, content: String,
        difficulty: String, minutes: Int, order: Int
    ) = LessonEntity(id, grade, subject, title, summary, summaryHi, content, difficulty, minutes, order)

    val lessons: List<LessonEntity> = listOf(
        lesson(
            1, 6, "Maths", "Fractions: Parts of a Whole",
            "What fractions mean, and how to compare and add them.",
            "भिन्न का अर्थ, और उन्हें कैसे तुलना करें और जोड़ें।",
            """
            A fraction shows part of a whole. In 3/4, the number below the line (4) is the
            denominator — it tells us into how many equal parts the whole is divided. The number
            above the line (3) is the numerator — it tells us how many parts we take.

            Think of a roti cut into 4 equal pieces. Eating 3 pieces means you ate 3/4 of the roti.

            Comparing fractions: if denominators are equal, the bigger numerator wins (3/5 > 2/5).
            If numerators are equal, the smaller denominator wins, because the pieces are bigger
            (1/3 > 1/5).

            Adding fractions needs a common denominator. 1/2 + 1/4: rewrite 1/2 as 2/4, then
            2/4 + 1/4 = 3/4. Equivalent fractions like 1/2 = 2/4 = 3/6 name the same amount.

            Remember: never add denominators. 1/2 + 1/2 is 1 whole, not 2/4 of a smaller piece —
            well, 2/4 is also 1/2, which shows why that method is wrong!
            """.trimIndent(),
            "BEGINNER", 10, 1
        ),
        lesson(
            2, 6, "Science", "Photosynthesis: How Plants Make Food",
            "How leaves use sunlight, water and air to make food and oxygen.",
            "पत्तियाँ सूर्य की रोशनी, पानी और हवा से भोजन और ऑक्सीजन कैसे बनाती हैं।",
            """
            Plants are producers — they make their own food by photosynthesis. The green pigment
            chlorophyll in leaves captures sunlight. Roots absorb water from the soil, and tiny
            pores called stomata take in carbon dioxide from the air.

            Using sunlight energy, the plant combines water and carbon dioxide to make glucose
            (sugar), its food. Oxygen is released as a by-product — this is the oxygen we breathe.

            Word equation: Carbon dioxide + Water —(sunlight, chlorophyll)—> Glucose + Oxygen.

            Photosynthesis slows in darkness, which is why plants grow poorly without light.
            Variegated leaves (part green, part white) make starch only in the green parts,
            proving chlorophyll is essential. The iodine test turns starch blue-black.
            """.trimIndent(),
            "BEGINNER", 12, 2
        ),
        lesson(
            3, 6, "English", "Parts of Speech",
            "Nouns, verbs, adjectives and friends — the building blocks of sentences.",
            "संज्ञा, क्रिया, विशेषण — वाक्यों की मूल इकाइयाँ।",
            """
            Every word in a sentence does a job. The eight parts of speech are: noun, pronoun,
            verb, adjective, adverb, preposition, conjunction and interjection.

            A noun names a person, place or thing: 'Asha', 'Delhi', 'book'. A pronoun replaces a
            noun: she, he, it, they. A verb shows action or state: run, read, is.

            An adjective describes a noun: 'a tall tree'. An adverb describes a verb: 'she ran
            quickly'. A preposition shows position or relation: in, on, under, before.
            A conjunction joins words or sentences: and, but, because. An interjection shows
            sudden feeling: Wow! Oh!

            Example: "The clever student solved the problem quickly." The = article,
            clever = adjective, student = noun, solved = verb, problem = noun, quickly = adverb.
            """.trimIndent(),
            "BEGINNER", 10, 3
        ),
        lesson(
            4, 6, "Social Science", "The Earth: Continents and Oceans",
            "The seven continents, five oceans, and why maps look the way they do.",
            "सात महाद्वीप, पाँच महासागर, और मानचित्र ऐसे क्यों दिखते हैं।",
            """
            About 71% of Earth's surface is covered by water. The land is divided into seven
            continents: Asia (largest), Africa, North America, South America, Antarctica,
            Europe and Australia (smallest).

            The five oceans are the Pacific (largest and deepest), Atlantic, Indian, Southern
            and Arctic (smallest). India is surrounded by the Indian Ocean to the south,
            the Arabian Sea to the west and the Bay of Bengal to the east.

            A globe is the truest model of Earth because Earth is spherical. Flat maps always
            distort something — size, shape or distance. The Equator (0° latitude) divides
            Earth into Northern and Southern hemispheres; the Prime Meridian (0° longitude)
            passes through Greenwich, London.
            """.trimIndent(),
            "BEGINNER", 10, 4
        ),
        lesson(
            5, 7, "Maths", "Integers: Numbers Below Zero",
            "Adding, subtracting and multiplying positive and negative numbers.",
            "धनात्मक और ऋणात्मक संख्याओं को जोड़ना, घटाना और गुणा करना।",
            """
            Integers are whole numbers and their negatives: ..., -3, -2, -1, 0, 1, 2, 3, ...
            On a number line, numbers increase to the right. -2 is greater than -5 because
            it is closer to zero — like owing ₹2 is better than owing ₹5.

            Adding: same signs, add and keep the sign: (-3) + (-4) = -7. Different signs,
            subtract the smaller from the larger and keep the larger's sign: (-7) + 4 = -3.

            Subtracting a negative is adding: 5 - (-2) = 7. Think of removing a debt.

            Multiplying: same signs give positive: (-3) × (-4) = 12. Different signs give
            negative: (-3) × 4 = -12. The same rule holds for division.
            """.trimIndent(),
            "INTERMEDIATE", 12, 5
        ),
        lesson(
            6, 7, "Science", "Heat and Temperature",
            "Conduction, convection, radiation — and why metals feel cold.",
            "चालन, संवहन, विकिरण — और धातुएँ ठंडी क्यों लगती हैं।",
            """
            Temperature measures how hot something is; heat is energy that flows from hotter
            to colder objects. Heat travels in three ways.

            Conduction is transfer through direct contact, mainly in solids. Metals are good
            conductors; wood and plastic are insulators. A steel spoon in hot tea heats up —
            that is conduction. Metals feel cold to touch because they conduct heat away from
            your hand quickly, not because they are colder.

            Convection happens in liquids and gases: warm fluid rises, cool fluid sinks,
            forming currents. This is how a room heater warms the whole room and how sea
            breezes form.

            Radiation needs no medium — the Sun's heat reaches Earth through empty space.
            Dark surfaces absorb and emit radiation better than shiny ones, which is why we
            wear light clothes in summer.
            """.trimIndent(),
            "INTERMEDIATE", 12, 6
        ),
        lesson(
            7, 7, "English", "Tenses: Present, Past, Future",
            "Using verb forms to show when something happens.",
            "क्रिया के रूपों से समय दिखाना — वर्तमान, भूत, भविष्य।",
            """
            Tense shows the time of an action. The three main tenses are present, past and
            future, and each has simple, continuous, perfect and perfect-continuous forms.

            Simple present for habits and facts: "She goes to school daily."
            Present continuous for actions happening now: "She is going now."
            Present perfect for completed actions with present relevance: "She has gone."

            Simple past for finished past actions: "She went yesterday."
            Past continuous for actions in progress in the past: "She was going when I called."

            Future: "She will go tomorrow" (simple), "She will be going" (continuous).
            Watch the time words — yesterday, now, tomorrow, since, for — they are clues
            to the correct tense. Subject-verb agreement matters too: he goes, they go.
            """.trimIndent(),
            "INTERMEDIATE", 12, 7
        ),
        lesson(
            8, 7, "Social Science", "The Mughal Empire",
            "From Babur to Aurangzeb: how an empire was built and governed.",
            "बाबर से औरंगज़ेब तक: साम्राज्य कैसे बना और चला।",
            """
            Babur founded the Mughal Empire after winning the First Battle of Panipat in 1526.
            His grandson Akbar (1556–1605) expanded and organised it: a mansabdari system of
            ranked officers, land revenue reforms under Todar Mal, and a policy of religious
            tolerance — he abolished the jizya tax and married into Rajput families.

            Jahangir and Shah Jahan continued the empire's wealth; Shah Jahan built the Taj
            Mahal (completed 1653). Aurangzeb (1658–1707) expanded the empire to its largest
            extent but constant wars drained the treasury and rebellions grew.

            Mughal administration divided the empire into subas (provinces). Persian was the
            court language, and miniature painting and Indo-Islamic architecture flourished.
            After Aurangzeb, weak successors and regional powers fragmented the empire.
            """.trimIndent(),
            "INTERMEDIATE", 14, 8
        ),
        lesson(
            9, 8, "Maths", "Linear Equations in One Variable",
            "Solving equations like 2x + 5 = 15, step by step.",
            "2x + 5 = 15 जैसे समीकरणों को चरण-दर-चरण हल करना।",
            """
            A linear equation in one variable has the variable with power 1, like 2x + 5 = 15.
            Solving means finding the value of x that makes both sides equal — like balancing
            a scale: whatever you do to one side, do to the other.

            Solve 2x + 5 = 15: subtract 5 from both sides → 2x = 10. Divide both sides by 2
            → x = 5. Check: 2(5) + 5 = 15. Correct.

            With brackets: 3(x - 2) = 12 → x - 2 = 4 → x = 6. With fractions, multiply through
            by the LCM first. With variables on both sides, collect x terms on one side:
            5x - 3 = 2x + 9 → 3x = 12 → x = 4.

            Word problems: define x clearly, form the equation, solve, then check the answer
            makes sense in the story (ages and lengths cannot be negative!).
            """.trimIndent(),
            "INTERMEDIATE", 14, 9
        ),
        lesson(
            10, 8, "Science", "Force and Pressure",
            "Push, pull, friction and why sharp knives cut better.",
            "धक्का, खिंचाव, घर्षण और तेज़ चाकू बेहतर क्यों काटता है।",
            """
            A force is a push or pull. It can move a resting object, stop a moving one, change
            speed or direction, or change shape. Force is measured in newtons (N).

            Friction opposes motion between surfaces in contact. It lets us walk and grip, but
            also wears out tyres and wastes energy as heat. Lubricants and ball bearings
            reduce friction; rough surfaces and treads increase it.

            Pressure = Force ÷ Area, measured in pascals. A sharp knife cuts better because
            the same force acts on a tiny area, creating huge pressure. Snowshoes and wide
            tractor tyres do the opposite — spread weight to reduce pressure.

            Liquids and gases also exert pressure in all directions. Atmospheric pressure at
            sea level is about 101,325 Pa — roughly the weight of a 10-metre column of water
            on every square metre, yet our bodies are built to withstand it.
            """.trimIndent(),
            "INTERMEDIATE", 14, 10
        ),
        lesson(
            11, 8, "Maths", "Squares, Cubes and Roots",
            "Square numbers, cube numbers, and finding roots without a calculator.",
            "वर्ग संख्याएँ, घन संख्याएँ, और बिना कैलकुलेटर के मूल निकालना।",
            """
            A square number is a number multiplied by itself: 7² = 49. Squares end only in
            0, 1, 4, 5, 6 or 9 — never 2, 3, 7 or 8. The square root reverses squaring:
            √49 = 7 because 7 × 7 = 49.

            Estimate roots between known squares: √50 lies between √49 = 7 and √64 = 8,
            much closer to 7, so about 7.07.

            A cube number multiplies a number three times: 4³ = 64. Cube roots reverse this:
            ∛64 = 4. Prime factorisation helps: 216 = 2³ × 3³, so ∛216 = 2 × 3 = 6.

            These appear everywhere: area of a square (side²), volume of a cube (side³),
            and the Pythagoras theorem a² + b² = c² for right-angled triangles.
            """.trimIndent(),
            "ADVANCED", 14, 11
        ),
        lesson(
            12, 8, "Science", "Light: Reflection and the Human Eye",
            "Laws of reflection, mirrors, and how your eye forms images.",
            "परावर्तन के नियम, दर्पण, और आँख छवि कैसे बनाती है।",
            """
            Light travels in straight lines. When it hits a smooth surface it reflects.
            Two laws govern reflection: the angle of incidence equals the angle of reflection,
            and the incident ray, reflected ray and normal all lie in the same plane.

            A plane mirror forms a virtual, erect, same-size image, laterally inverted
            (left and right swapped). Concave mirrors converge light — used in torches,
            shaving mirrors and dentist mirrors. Convex mirrors diverge light and give a wide
            field of view — used as vehicle rear-view mirrors.

            In the human eye, the cornea and lens focus light onto the retina, where
            photoreceptor cells (rods for dim light, cones for colour) convert it to signals
            for the brain. The iris controls pupil size. Common defects: myopia (near-sight,
            corrected by concave lens) and hypermetropia (far-sight, corrected by convex lens).
            """.trimIndent(),
            "ADVANCED", 15, 12
        )
    )

    private fun q(
        id: Long, lessonId: Long, question: String,
        options: List<String>, correct: Int, explanation: String
    ) = QuizQuestionEntity(id, lessonId, question, options.joinToString("||"), correct, explanation)

    val questions: List<QuizQuestionEntity> = listOf(
        // Lesson 1 — Fractions
        q(101, 1, "In the fraction 3/4, what is the denominator?", listOf("3", "4", "7", "1"), 1, "The denominator is the number below the line: 4 equal parts."),
        q(102, 1, "Which is greater: 1/3 or 1/5?", listOf("1/5", "1/3", "They are equal", "Cannot say"), 1, "Same numerator: smaller denominator means bigger pieces, so 1/3 > 1/5."),
        q(103, 1, "1/2 + 1/4 = ?", listOf("2/6", "1/6", "3/4", "2/4"), 2, "1/2 = 2/4, and 2/4 + 1/4 = 3/4."),
        q(104, 1, "Which fraction equals 1/2?", listOf("2/6", "3/6", "4/6", "5/6"), 1, "3/6 simplifies to 1/2."),
        // Lesson 2 — Photosynthesis
        q(201, 2, "Which pigment captures sunlight in leaves?", listOf("Haemoglobin", "Chlorophyll", "Melanin", "Starch"), 1, "Chlorophyll is the green pigment that absorbs sunlight."),
        q(202, 2, "What gas do plants release during photosynthesis?", listOf("Carbon dioxide", "Nitrogen", "Oxygen", "Hydrogen"), 2, "Oxygen is released as a by-product."),
        q(203, 2, "Through which parts do leaves take in carbon dioxide?", listOf("Roots", "Stomata", "Stem", "Flowers"), 1, "Stomata are tiny pores in leaves."),
        q(204, 2, "The iodine test for starch turns:", listOf("Red", "Green", "Blue-black", "Colourless"), 2, "Iodine turns blue-black in the presence of starch."),
        // Lesson 3 — Parts of speech
        q(301, 3, "In 'The clever student solved it', 'clever' is a/an:", listOf("Noun", "Verb", "Adjective", "Adverb"), 2, "Clever describes the noun 'student' — an adjective."),
        q(302, 3, "Which word is a pronoun?", listOf("Delhi", "She", "Quickly", "Under"), 1, "'She' replaces a noun — a pronoun."),
        q(303, 3, "'She ran quickly.' The word 'quickly' is:", listOf("Adjective", "Adverb", "Verb", "Conjunction"), 1, "Quickly describes how she ran — an adverb."),
        q(304, 3, "Which word joins two sentences?", listOf("Wow", "Under", "Because", "Book"), 2, "'Because' is a conjunction."),
        // Lesson 4 — Continents and oceans
        q(401, 4, "Which is the largest continent?", listOf("Africa", "Asia", "Europe", "Australia"), 1, "Asia is the largest continent."),
        q(402, 4, "Which ocean lies to the south of India?", listOf("Pacific", "Atlantic", "Indian", "Arctic"), 2, "The Indian Ocean is south of India."),
        q(403, 4, "The Equator is at latitude:", listOf("90°", "45°", "0°", "23.5°"), 2, "The Equator is 0° latitude."),
        q(404, 4, "About how much of Earth is covered by water?", listOf("29%", "50%", "71%", "90%"), 2, "About 71% of Earth's surface is water."),
        // Lesson 5 — Integers
        q(501, 5, "(-3) + (-4) = ?", listOf("7", "-7", "-1", "1"), 1, "Same signs: add and keep the sign → -7."),
        q(502, 5, "5 - (-2) = ?", listOf("3", "-3", "7", "-7"), 2, "Subtracting a negative is adding: 5 + 2 = 7."),
        q(503, 5, "(-3) × (-4) = ?", listOf("-12", "12", "-7", "7"), 1, "Same signs multiply to positive: 12."),
        q(504, 5, "Which is greater: -2 or -5?", listOf("-5", "-2", "Equal", "Cannot say"), 1, "-2 is closer to zero, so it is greater."),
        // Lesson 6 — Heat
        q(601, 6, "Heat transfer through direct contact in solids is:", listOf("Convection", "Radiation", "Conduction", "Evaporation"), 2, "Conduction is transfer by contact."),
        q(602, 6, "The Sun's heat reaches Earth by:", listOf("Conduction", "Convection", "Radiation", "Friction"), 2, "Radiation needs no medium."),
        q(603, 6, "Why does a steel spoon feel colder than a wooden one?", listOf("Steel is colder", "Steel conducts heat away from your hand faster", "Wood produces heat", "Steel is heavier"), 1, "Metals conduct heat away from skin quickly."),
        q(604, 6, "Sea breezes form mainly due to:", listOf("Radiation", "Convection", "Conduction", "Magnetism"), 1, "Warm air rises and cool air moves in — convection currents."),
        // Lesson 7 — Tenses
        q(701, 7, "'She goes to school daily' is:", listOf("Simple past", "Simple present", "Present continuous", "Future"), 1, "Habits use simple present."),
        q(702, 7, "'She is going now' is:", listOf("Present continuous", "Simple present", "Past perfect", "Simple future"), 0, "Action happening now: present continuous."),
        q(703, 7, "Choose the correct sentence:", listOf("He go daily", "He goes daily", "He going daily", "He gone daily"), 1, "He/she/it takes 'goes' in simple present."),
        q(704, 7, "'She went yesterday' — the time word is:", listOf("She", "Went", "Yesterday", "None"), 2, "'Yesterday' signals simple past."),
        // Lesson 8 — Mughals
        q(801, 8, "Who founded the Mughal Empire?", listOf("Akbar", "Babur", "Aurangzeb", "Humayun"), 1, "Babur won at Panipat in 1526 and founded the empire."),
        q(802, 8, "The Taj Mahal was built by:", listOf("Akbar", "Jahangir", "Shah Jahan", "Babur"), 2, "Shah Jahan built the Taj Mahal."),
        q(803, 8, "Akbar's land revenue system was organised by:", listOf("Birbal", "Todar Mal", "Tansen", "Abul Fazl"), 1, "Raja Todar Mal organised land revenue."),
        q(804, 8, "The Mughal Empire was largest under:", listOf("Babur", "Akbar", "Shah Jahan", "Aurangzeb"), 3, "Aurangzeb expanded it to its greatest extent."),
        // Lesson 9 — Linear equations
        q(901, 9, "Solve 2x + 5 = 15", listOf("x = 10", "x = 5", "x = 7.5", "x = 2"), 1, "2x = 10, so x = 5."),
        q(902, 9, "Solve 5x - 3 = 2x + 9", listOf("x = 2", "x = 3", "x = 4", "x = 6"), 2, "3x = 12, so x = 4."),
        q(903, 9, "Solve 3(x - 2) = 12", listOf("x = 4", "x = 6", "x = 2", "x = 10"), 1, "x - 2 = 4, so x = 6."),
        q(904, 9, "First step to solve x/2 + 3 = 7:", listOf("Multiply by 2", "Subtract 3 from both sides", "Add 7", "Divide by 3"), 1, "Undo +3 first: x/2 = 4, then x = 8."),
        // Lesson 10 — Force and pressure
        q(1001, 10, "Pressure equals:", listOf("Force × Area", "Force ÷ Area", "Area ÷ Force", "Force + Area"), 1, "Pressure = Force / Area."),
        q(1002, 10, "A sharp knife cuts better because it:", listOf("Is heavier", "Creates more pressure on a small area", "Has less friction", "Is longer"), 1, "Same force, tiny area → huge pressure."),
        q(1003, 10, "Force is measured in:", listOf("Pascals", "Joules", "Newtons", "Watts"), 2, "Force is measured in newtons."),
        q(1004, 10, "Ball bearings are used to:", listOf("Increase friction", "Reduce friction", "Increase pressure", "Store energy"), 1, "Ball bearings reduce friction."),
        // Lesson 11 — Squares and cubes
        q(1101, 11, "√49 = ?", listOf("6", "7", "8", "24.5"), 1, "7 × 7 = 49."),
        q(1102, 11, "A square number can never end in:", listOf("1", "4", "7", "9"), 2, "Squares never end in 2, 3, 7 or 8."),
        q(1103, 11, "∛216 = ?", listOf("4", "5", "6", "8"), 2, "6³ = 216."),
        q(1104, 11, "4³ = ?", listOf("12", "16", "64", "81"), 2, "4 × 4 × 4 = 64."),
        // Lesson 12 — Light
        q(1201, 12, "Angle of incidence equals:", listOf("Angle of refraction", "Angle of reflection", "90°", "0°"), 1, "First law of reflection."),
        q(1202, 12, "Vehicle rear-view mirrors are:", listOf("Concave", "Convex", "Plane", "None"), 1, "Convex mirrors give a wide field of view."),
        q(1203, 12, "Myopia (near-sight) is corrected by a:", listOf("Convex lens", "Concave lens", "Plane mirror", "Prism"), 1, "Concave lens corrects myopia."),
        q(1204, 12, "A plane mirror image is:", listOf("Real and inverted", "Virtual, erect, same size", "Magnified", "Smaller"), 1, "Plane mirror: virtual, erect, same size, laterally inverted.")
    )

    suspend fun seedIfEmpty(db: EduNovaDatabase) {
        if (db.lessonDao().lessonCount() == 0) {
            db.lessonDao().insertLessons(lessons)
            db.lessonDao().insertQuestions(questions)
        }
    }
}
