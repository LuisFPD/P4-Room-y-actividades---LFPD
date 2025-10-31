//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

data class Player(
    val name: String,
    var totalScore: Int = 0,
    var turnNumber: Int = 0,
    var usedOptions: BooleanArray = BooleanArray(13) { false },
    var isAI: Boolean = false
)
