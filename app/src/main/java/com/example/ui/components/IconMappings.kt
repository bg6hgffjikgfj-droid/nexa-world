package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.GameType

fun sectionIcon(sectionId: String): ImageVector = when (sectionId) {
    "sec_culture" -> Icons.Rounded.AutoAwesome
    "sec_general" -> Icons.Rounded.Public
    "sec_science" -> Icons.Rounded.Science
    "sec_history" -> Icons.Rounded.HistoryEdu
    "sec_arabic" -> Icons.AutoMirrored.Rounded.MenuBook
    "sec_english" -> Icons.Rounded.Translate
    "sec_brain_games" -> Icons.Rounded.Psychology
    "sec_word_games" -> Icons.Rounded.Extension
    "sec_daily" -> Icons.Rounded.CalendarToday
    "sec_facts" -> Icons.Rounded.Lightbulb
    else -> Icons.Rounded.School
}

fun standaloneCategoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "cat_general" -> Icons.Rounded.Public
    "cat_islamic" -> Icons.Rounded.Mosque
    "cat_history" -> Icons.Rounded.HistoryEdu
    "cat_geography" -> Icons.Rounded.TravelExplore
    "cat_science" -> Icons.Rounded.Science
    "cat_sports" -> Icons.Rounded.SportsSoccer
    "cat_arabic" -> Icons.AutoMirrored.Rounded.MenuBook
    "cat_english" -> Icons.Rounded.Translate
    "cat_tech" -> Icons.Rounded.Computer
    "cat_logic" -> Icons.Rounded.Psychology
    else -> Icons.Rounded.Quiz
}

fun quizIcon(quizId: String): ImageVector = when (quizId) {
    "culture" -> Icons.Rounded.AutoAwesome
    "general", "standalone_general" -> Icons.Rounded.Public
    "standalone_islamic" -> Icons.Rounded.Mosque
    "science", "standalone_science" -> Icons.Rounded.Science
    "history", "standalone_history" -> Icons.Rounded.HistoryEdu
    "standalone_geography" -> Icons.Rounded.TravelExplore
    "standalone_sports" -> Icons.Rounded.SportsSoccer
    "arabic" -> Icons.AutoMirrored.Rounded.MenuBook
    "english" -> Icons.Rounded.Translate
    "daily" -> Icons.Rounded.CalendarToday
    else -> Icons.Rounded.Quiz
}

fun gameIcon(gameType: GameType): ImageVector = when (gameType) {
    GameType.MEMORY_MATCH -> Icons.Rounded.Psychology
    GameType.COLOR_FOCUS -> Icons.Rounded.Speed
    GameType.WORD_SCRAMBLE -> Icons.Rounded.Translate
    GameType.RIDDLES -> Icons.Rounded.Extension
    GameType.MENTAL_MATH -> Icons.Rounded.Calculate
    GameType.ODD_ONE_OUT -> Icons.Rounded.FilterCenterFocus
    GameType.SEQUENCE_MEMORY -> Icons.Rounded.GridView
    GameType.QUICK_WIT -> Icons.Rounded.Bolt
}

fun articleCategoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "cat_art_science" -> Icons.Rounded.Science
    "cat_art_tech_ai" -> Icons.Rounded.Computer
    "cat_art_history" -> Icons.Rounded.HistoryEdu
    "cat_art_geography" -> Icons.Rounded.TravelExplore
    "cat_art_islamic" -> Icons.Rounded.Mosque
    "cat_art_english" -> Icons.Rounded.Translate
    "cat_art_learning" -> Icons.Rounded.Lightbulb
    else -> Icons.AutoMirrored.Rounded.MenuBook
}
