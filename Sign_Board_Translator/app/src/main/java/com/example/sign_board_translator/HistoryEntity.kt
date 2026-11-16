package com.example.sign_board_translator

import androidx.room.Entity
import androidx.room.PrimaryKey

// One row in the "history" table
@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val date: String
)
