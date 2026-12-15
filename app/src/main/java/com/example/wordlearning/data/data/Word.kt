package com.example.wordlearning.data.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName= "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var title: String,
    var meaning: String,
    var synonyms: String,
    var details: String,
    var createdAt: Long,
    var isAvailable: Boolean = true,
    var isCompleted: Boolean = false
){
}