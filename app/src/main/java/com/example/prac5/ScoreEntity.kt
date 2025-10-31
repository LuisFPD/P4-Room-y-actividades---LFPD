//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val points: Int,
    val dateTime: Long
)
