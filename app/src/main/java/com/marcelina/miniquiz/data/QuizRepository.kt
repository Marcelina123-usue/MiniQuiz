package com.marcelina.miniquiz.data

import android.content.Context
import org.json.JSONArray

class QuizRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("miniquiz_prefs", Context.MODE_PRIVATE)

    fun loadQuestions(): Result<List<Question>> {
        return try {
            val jsonString = context.assets.open("questions.json")
                .bufferedReader()
                .use { it.readText() }

            val jsonArray = JSONArray(jsonString)
            val questions = mutableListOf<Question>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val optionsArray = obj.getJSONArray("options")
                val options = List(optionsArray.length()) { index ->
                    optionsArray.getString(index)
                }

                questions.add(
                    Question(
                        id = obj.getInt("id"),
                        question = obj.getString("question"),
                        options = options,
                        correctIndex = obj.getInt("correctIndex")
                    )
                )
            }

            if (questions.isEmpty()) {
                Result.failure(Exception("Список вопросов пуст"))
            } else {
                Result.success(questions)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getBestScore(): Int {
        return prefs.getInt("best_score", 0)
    }

    fun saveBestScore(score: Int) {
        if (score > getBestScore()) {
            prefs.edit().putInt("best_score", score).apply()
        }
    }
}
