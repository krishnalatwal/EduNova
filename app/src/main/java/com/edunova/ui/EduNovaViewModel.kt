package com.edunova.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edunova.EduNovaApplication
import com.edunova.data.BookmarkEntity
import com.edunova.data.LessonEntity
import com.edunova.data.ProgressEntity
import com.edunova.data.QuizQuestionEntity
import com.edunova.data.StudentEntity
import com.edunova.domain.QuizEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(val fromUser: Boolean, val text: String)

class EduNovaViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as EduNovaApplication
    private val repo = app.repository

    val student: StateFlow<StudentEntity?> = repo.observeStudent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val lessons: StateFlow<List<LessonEntity>> = repo.observeLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val progress: StateFlow<List<ProgressEntity>> = repo.observeProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repo.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _chat = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chat: StateFlow<List<ChatMessage>> = _chat

    private val _chatBusy = MutableStateFlow(false)
    val chatBusy: StateFlow<Boolean> = _chatBusy

    private val _hasApiKey = MutableStateFlow(app.keyStore.hasApiKey())
    val hasApiKey: StateFlow<Boolean> = _hasApiKey

    fun clearMessage() { _message.value = null }
    fun showMessage(text: String) { _message.value = text }

    fun createProfile(name: String, grade: Int, language: String) {
        viewModelScope.launch { repo.createProfile(name, grade, language) }
    }

    fun updateProfile(name: String, grade: Int, language: String) {
        viewModelScope.launch {
            repo.updateProfile(name, grade, language)
            _message.value = "Profile saved"
        }
    }

    fun completeLesson(lessonId: Long) {
        viewModelScope.launch {
            repo.completeLesson(lessonId)
            _message.value = "Lesson complete · +20 XP"
        }
    }

    fun loadQuestions(lessonId: Long, onLoaded: (List<QuizQuestionEntity>) -> Unit) {
        viewModelScope.launch { onLoaded(repo.questionsFor(lessonId)) }
    }

    fun submitQuiz(lessonId: Long, answers: List<Int>, onResult: (QuizEngine.Result) -> Unit) {
        viewModelScope.launch { onResult(repo.submitQuiz(lessonId, answers)) }
    }

    fun toggleBookmark(lessonId: Long, currentlyBookmarked: Boolean) {
        viewModelScope.launch { repo.toggleBookmark(lessonId, currentlyBookmarked) }
    }

    fun askTutor(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || _chatBusy.value) return
        _chat.value = _chat.value + ChatMessage(fromUser = true, text = trimmed)
        _chatBusy.value = true
        viewModelScope.launch {
            val answer = app.tutorService.ask(
                trimmed,
                lessons.value,
                student.value?.grade ?: 6
            )
            _chat.value = _chat.value + ChatMessage(fromUser = false, text = answer)
            _chatBusy.value = false
        }
    }

    fun saveApiKey(apiKey: String) {
        app.keyStore.saveApiKey(apiKey)
        _hasApiKey.value = app.keyStore.hasApiKey()
        _message.value = if (_hasApiKey.value) "API key saved securely on this device"
        else "API key removed — offline tutor active"
    }

    fun resetAll() {
        viewModelScope.launch {
            repo.resetAll()
            _chat.value = emptyList()
            _message.value = "Progress reset"
        }
    }
}
