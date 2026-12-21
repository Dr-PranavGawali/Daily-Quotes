package com.example.dailyquotes

import android.content.Context
import androidx.compose.ui.graphics.Color

data class Quote(
    val id: Int,
    val text: String,
    val author: String,
    val category: String,
    val imageRes: Int? = null
)

data class CategoryInfo(
    val name: String,
    val backdrop: List<Color>
)

val quoteCategories = listOf(
    CategoryInfo("Motivational", listOf(Color(0xFF1A2980), Color(0xFF26D0CE))),
    CategoryInfo("Love", listOf(Color(0xFF8E2DE2), Color(0xFFDA4453))),
    CategoryInfo("Sad", listOf(Color(0xFF232526), Color(0xFF414345))),
    CategoryInfo("Attitude", listOf(Color(0xFF0F2027), Color(0xFF2C5364))),
    CategoryInfo("Friendship", listOf(Color(0xFF134E5E), Color(0xFF71B280))),
    CategoryInfo("Life", listOf(Color(0xFF42275A), Color(0xFF734B6D)))
)

val scenicGradients: List<List<Color>> = listOf(
    listOf(Color(0xFF141E30), Color(0xFF243B55)),
    listOf(Color(0xFF41295A), Color(0xFF2F0743)),
    listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)),
    listOf(Color(0xFF870000), Color(0xFF190A05)),
    listOf(Color(0xFF134E5E), Color(0xFF71B280)),
    listOf(Color(0xFF355C7D), Color(0xFF6C5B7B), Color(0xFFC06C84))
)

// After uploading images to app/src/main/res/drawable/, change `null` to e.g. R.drawable.bg_motivation
val starterQuotes = listOf(
    Quote(1, "Start where you are. Use what you have. Do what you can.", "Arthur Ashe", "Motivational", imageRes = null),
    Quote(2, "Dream big, work quietly, let your results make the noise.", "Unknown", "Motivational", imageRes = null),
    Quote(3, "Discipline is choosing between what you want now and what you want most.", "Unknown", "Motivational", imageRes = null),
    Quote(4, "Where there is love there is life.", "Mahatma Gandhi", "Love", imageRes = null),
    Quote(5, "In all the world, there is no heart for me like yours.", "Maya Angelou", "Love", imageRes = null),
    Quote(6, "You are my favorite notification and my calmest place.", "Unknown", "Love", imageRes = null),
    Quote(7, "Tears are words the heart can't express.", "Unknown", "Sad", imageRes = null),
    Quote(8, "Some people leave, and the silence they leave behind says everything.", "Unknown", "Sad", imageRes = null),
    Quote(9, "It hurts when you care too much for someone who stops trying.", "Unknown", "Sad", imageRes = null),
    Quote(10, "Silence is the best reply to a fool.", "Unknown", "Attitude", imageRes = null),
    Quote(11, "I don't chase attention. I focus on becoming undeniable.", "Unknown", "Attitude", imageRes = null),
    Quote(12, "My circle is small because I value peace over noise.", "Unknown", "Attitude", imageRes = null),
    Quote(13, "A real friend walks in when the rest of the world walks out.", "Walter Winchell", "Friendship", imageRes = null),
    Quote(14, "Good friends are like stars. You don't always see them, but they're there.", "Unknown", "Friendship", imageRes = null),
    Quote(15, "Life is what happens when you're busy making other plans.", "John Lennon", "Life", imageRes = null),
    Quote(16, "Not every chapter is happy, but every chapter teaches you something.", "Unknown", "Life", imageRes = null)
)

object FavoritesStore {
    private const val PREFS_NAME = "daily_quotes_prefs"
    private const val KEY_FAVORITES = "favorite_ids"

    fun load(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITES, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    fun save(context: Context, ids: Set<Int>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putStringSet(KEY_FAVORITES, ids.map { it.toString() }.toSet())
            .apply()
    }
}
