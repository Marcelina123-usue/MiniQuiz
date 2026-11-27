package com.marcelina.miniquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.marcelina.miniquiz.data.QuizRepository
import com.marcelina.miniquiz.ui.home.HomeScreen
import com.marcelina.miniquiz.ui.quiz.QuizScreen
import com.marcelina.miniquiz.ui.quiz.QuizViewModel
import com.marcelina.miniquiz.ui.result.ResultScreen
import com.marcelina.miniquiz.ui.theme.MiniQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = QuizRepository(applicationContext)
        val viewModel = QuizViewModel(repository)

        setContent {
            MiniQuizTheme {
                val uiState by viewModel.uiState.collectAsState()
                var currentScreen by remember { mutableStateOf("home") }

                when (currentScreen) {
                    "home" -> {
                        HomeScreen(
                            bestScore = uiState.bestScore,
                            onStartClick = {
                                viewModel.startQuiz()
                                currentScreen = "quiz"
                            }
                        )
                    }
                    "quiz" -> {
                        if (uiState.isFinished) {
                            currentScreen = "result"
                        } else {
                            QuizScreen(
                                uiState = uiState,
                                onAnswerClick = { index -> viewModel.selectAnswer(index) },
                                onRetryLoadClick = { viewModel.startQuiz() }
                            )
                        }
                    }
                    "result" -> {
                        ResultScreen(
                            score = uiState.score,
                            totalQuestions = uiState.questions.size,
                            onRetryClick = {
                                viewModel.startQuiz()
                                currentScreen = "quiz"
                            },
                            onHomeClick = {
                                viewModel.loadBestScore()
                                currentScreen = "home"
                            }
                        )
                    }
                }
            }
        }
    }
}
