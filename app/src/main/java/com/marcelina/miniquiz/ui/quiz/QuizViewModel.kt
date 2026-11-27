package com.marcelina.miniquiz.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcelina.miniquiz.data.Question
import com.marcelina.miniquiz.data.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val bestScore: Int = 0,
    val timeLeft: Int = 15,
    val isFinished: Boolean = false,
    val errorMessage: String? = null
)

class QuizViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadBestScore()
    }

    fun loadBestScore() {
        _uiState.update { it.copy(bestScore = repository.getBestScore()) }
    }

    fun startQuiz() {
        timerJob?.cancel()
        val result = repository.loadQuestions()

        result.onSuccess { list ->
            _uiState.update {
                it.copy(
                    questions = list,
                    currentIndex = 0,
                    score = 0,
                    timeLeft = 15,
                    isFinished = false,
                    errorMessage = null
                )
            }
            startTimer()
        }.onFailure {
            _uiState.update {
                it.copy(
                    questions = emptyList(),
                    errorMessage = "Не удалось загрузить вопросы"
                )
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (seconds in 15 downTo 1) {
                _uiState.update { it.copy(timeLeft = seconds) }
                delay(1000L)
            }
            _uiState.update { it.copy(timeLeft = 0) }
            nextQuestion()
        }
    }

    fun selectAnswer(selectedIndex: Int) {
        val currentState = _uiState.value
        val currentQuestion = currentState.questions.getOrNull(currentState.currentIndex) ?: return

        val isCorrect = selectedIndex == currentQuestion.correctIndex
        val updatedScore = if (isCorrect) currentState.score + 1 else currentState.score

        _uiState.update { it.copy(score = updatedScore) }
        nextQuestion()
    }

    private fun nextQuestion() {
        timerJob?.cancel()
        val currentState = _uiState.value
        val nextIndex = currentState.currentIndex + 1

        if (nextIndex < currentState.questions.size) {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    timeLeft = 15
                )
            }
            startTimer()
        } else {
            repository.saveBestScore(currentState.score)
            _uiState.update {
                it.copy(
                    isFinished = true,
                    bestScore = repository.getBestScore()
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
