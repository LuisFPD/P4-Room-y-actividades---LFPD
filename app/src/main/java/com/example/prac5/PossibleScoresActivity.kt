//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

class PossibleScoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val diceValues = intent.getIntArrayExtra("diceValues") ?: intArrayOf(1,1,1,1,1)
        val usedOptions = intent.getBooleanArrayExtra("usedOptions") ?: BooleanArray(13) { false }

        setContent {
            PossibleScoresScreen(diceValues, usedOptions)
        }
    }

    @Composable
    fun PossibleScoresScreen(diceValues: IntArray, usedOptions: BooleanArray) {
        val scoringOptions = listOf(
            "Aces (1)", "Twos (2)", "Threes (3)", "Fours (4)", "Fives (5)", "Sixes (6)",
            "3 of a Kind", "4 of a Kind", "Full House", "Small Straight", "Large Straight",
            "Yahtzee", "Chance"
        )

        val pointsList = scoringOptions.map { calculateScore(diceValues, it) }

        var checkedIndex by rememberSaveable { mutableStateOf(-1) }
        val disabledOptions = rememberSaveable { usedOptions.toMutableList() }

        val diceImages = listOf(
            R.drawable.dice_1,
            R.drawable.dice_2,
            R.drawable.dice_3,
            R.drawable.dice_4,
            R.drawable.dice_5,
            R.drawable.dice_6
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Posibles Combinaciones", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                diceValues.forEach { value ->
                    Image(
                        painter = painterResource(id = diceImages[value - 1]),
                        contentDescription = "Dado $value",
                        modifier = Modifier
                            .size(60.dp)
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            scoringOptions.forEachIndexed { index, option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = checkedIndex == index,
                        onCheckedChange = { checked ->
                            if (!disabledOptions[index]) {
                                checkedIndex = if (checked) index else -1
                            }
                        },
                        enabled = !disabledOptions[index]
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("$option → ${pointsList[index]} pts")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                if (checkedIndex != -1) {
                    val resultIntent = Intent()
                    resultIntent.putExtra("selectedOptionIndex", checkedIndex)
                    resultIntent.putExtra("points", pointsList[checkedIndex])
                    setResult(Activity.RESULT_OK, resultIntent)
                    finish()
                }
            }) {
                Text("Aceptar y Cambiar Turno")
            }
        }
    }

    private fun calculateScore(diceValues: IntArray, option: String): Int {
        val counts = IntArray(6) { 0 }
        diceValues.forEach { counts[it - 1]++ }

        return when(option) {
            "Aces (1)" -> counts[0] * 1
            "Twos (2)" -> counts[1] * 2
            "Threes (3)" -> counts[2] * 3
            "Fours (4)" -> counts[3] * 4
            "Fives (5)" -> counts[4] * 5
            "Sixes (6)" -> counts[5] * 6
            "3 of a Kind" -> if (counts.any { it >= 3 }) diceValues.sum() else 0
            "4 of a Kind" -> if (counts.any { it >= 4 }) diceValues.sum() else 0
            "Full House" -> if (counts.contains(3) && counts.contains(2)) 25 else 0
            "Small Straight" -> if (hasSmallStraight(diceValues)) 30 else 0
            "Large Straight" -> if (hasLargeStraight(diceValues)) 40 else 0
            "Yahtzee" -> if (counts.any { it == 5 }) 50 else 0
            "Chance" -> diceValues.sum()
            else -> 0
        }
    }

    private fun hasSmallStraight(dice: IntArray): Boolean {
        val set = dice.toSet()
        return set.containsAll(listOf(1,2,3,4)) ||
                set.containsAll(listOf(2,3,4,5)) ||
                set.containsAll(listOf(3,4,5,6))
    }

    private fun hasLargeStraight(dice: IntArray): Boolean {
        val set = dice.toSet()
        return set == setOf(1,2,3,4,5) || set == setOf(2,3,4,5,6)
    }
}
