package com.marcelina.miniquiz

import com.marcelina.miniquiz.data.Question
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizLogicTest {

    private val sampleQuestions = listOf(
        Question(1, "Вопрос 1", listOf("A", "B", "C", "D"), correctIndex = 1),
        Question(2, "Вопрос 2", listOf("A", "B", "C", "D"), correctIndex = 0)
    )

    @Test
    fun checkCorrectAnswerIncreasesScore() {
        val question = sampleQuestions[0]
        val selectedOption = 1
        var score = 0

        if (selectedOption == question.correctIndex) {
            score++
        }

        assertEquals(1, score)
    }

    @Test
    fun checkWrongAnswerDoesNotIncreaseScore() {
        val question = sampleQuestions[0]
        val selectedOption = 3
        var score = 0

        if (selectedOption == question.correctIndex) {
            score++
        }

        assertEquals(0, score)
    }

    @Test
    fun checkQuestionBoundsAndCompletion() {
        val total = sampleQuestions.size
        val currentIndex = 1
        val isLastQuestion = (currentIndex + 1) >= total

        assertTrue(isLastQuestion)
        assertFalse(sampleQuestions.isEmpty())
    }
}
