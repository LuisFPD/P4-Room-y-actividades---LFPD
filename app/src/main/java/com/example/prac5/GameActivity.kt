//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GameActivity : ComponentActivity() {

    private val maxTurns = 13
    private lateinit var db: ScoreDatabase
    private lateinit var players: MutableList<Player>
    private lateinit var isAIList: BooleanArray
    private var currentPlayerIndex by mutableStateOf(0)

    private var throwNumber by mutableStateOf(0)
    private var diceValues by mutableStateOf(List(5) { 0 })
    private var saved by mutableStateOf(List(5) { false })
    private var lastTurnScore by mutableStateOf(0)
    private var usedOptionName by mutableStateOf("")
    private var isAITurnComplete by mutableStateOf(false)

    private var isNextTurnLaunching = false
    private var isLaunchingScores = false
    private var isLaunchingCurrentScores = false
    private var isFinishingGame = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = ScoreDatabase.getDatabase(this)

        val names = intent.getStringArrayListExtra("playerNames") ?: arrayListOf()
        isAIList = intent.getBooleanArrayExtra("isAIList") ?: BooleanArray(names.size) { false }
        players = names.mapIndexed { index, name ->
            val actualName = if (isAIList[index]) "IA ${index + 1}" else name
            Player(actualName)
        }.toMutableList()


        savedInstanceState?.let {
            currentPlayerIndex = it.getInt("currentPlayerIndex", 0)
            throwNumber = it.getInt("throwNumber", 0)
            diceValues = it.getIntegerArrayList("diceValues")?.toList() ?: List(5) { 0 }
            saved = it.getBooleanArray("saved")?.toList() ?: List(5) { false }
            lastTurnScore = it.getInt("lastTurnScore", 0)
            usedOptionName = it.getString("usedOptionName") ?: ""
            isAITurnComplete = it.getBoolean("isAITurnComplete", false)
            val playerTurnNumbers = it.getIntegerArrayList("playerTurnNumbers")
            val playerScores = it.getIntegerArrayList("playerScores")
            if (playerTurnNumbers != null && playerScores != null) {
                players.forEachIndexed { index, player ->
                    player.turnNumber = playerTurnNumbers.getOrElse(index) { 0 }
                    player.totalScore = playerScores.getOrElse(index) { 0 }
                }
            }
        }

        setContent { GameScreen() }


        val currentPlayer = players[currentPlayerIndex]
        if (isAIList[currentPlayerIndex] && !isAITurnComplete && currentPlayer.turnNumber < maxTurns) {
            playAITurn()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("currentPlayerIndex", currentPlayerIndex)
        outState.putInt("throwNumber", throwNumber)
        outState.putIntegerArrayList("diceValues", ArrayList(diceValues))
        outState.putBooleanArray("saved", saved.toBooleanArray())
        outState.putInt("lastTurnScore", lastTurnScore)
        outState.putString("usedOptionName", usedOptionName)
        outState.putBoolean("isAITurnComplete", isAITurnComplete)
        outState.putIntegerArrayList("playerTurnNumbers", ArrayList(players.map { it.turnNumber }))
        outState.putIntegerArrayList("playerScores", ArrayList(players.map { it.totalScore }))
    }

    private fun nextTurnOrFinish() {
        if (isFinishingGame) return
        if (players.all { it.turnNumber == maxTurns }) {
            isFinishingGame = true
            CoroutineScope(Dispatchers.IO).launch {
                players.forEach { player ->
                    val score = ScoreEntity(
                        playerName = player.name,
                        points = player.totalScore,
                        dateTime = System.currentTimeMillis()
                    )
                    db.scoreDao().insert(score)
                }
            }
            FinalScoresActivity.currentPlayers = players
            startActivity(Intent(this@GameActivity, FinalScoresActivity::class.java))
            finish()
        } else {
            do {
                currentPlayerIndex = (currentPlayerIndex + 1) % players.size
            } while (players[currentPlayerIndex].turnNumber >= maxTurns)

            throwNumber = 0
            saved = List(5) { false }
            diceValues = List(5) { Random.nextInt(1, 7) }
            isAITurnComplete = false
            isNextTurnLaunching = false

            val currentPlayer = players[currentPlayerIndex]
            if (isAIList[currentPlayerIndex] && currentPlayer.turnNumber < maxTurns) {
                playAITurn()
            }
        }
    }

    private fun playAITurn() {
        val aiPlayer = players[currentPlayerIndex]
        diceValues = List(5) { Random.nextInt(1, 7) }
        throwNumber = 1
        val possibleScores = calculatePossibleScores(diceValues, aiPlayer.usedOptions)
        val bestOption = possibleScores.maxByOrNull { it.second }!!
        lastTurnScore = bestOption.second
        usedOptionName = bestOption.first
        aiPlayer.totalScore += lastTurnScore
        aiPlayer.usedOptions[getOptionIndex(bestOption.first)] = true
        aiPlayer.turnNumber++
        isAITurnComplete = true
    }

    private fun calculatePossibleScores(dice: List<Int>, usedOptions: BooleanArray): List<Pair<String, Int>> {
        val counts = IntArray(6) { 0 }
        dice.forEach { counts[it - 1]++ }
        val options = listOf(
            "Aces (1)" to counts[0] * 1,
            "Twos (2)" to counts[1] * 2,
            "Threes (3)" to counts[2] * 3,
            "Fours (4)" to counts[3] * 4,
            "Fives (5)" to counts[4] * 5,
            "Sixes (6)" to counts[5] * 6,
            "3 of a Kind" to if (counts.any { it >= 3 }) dice.sum() else 0,
            "4 of a Kind" to if (counts.any { it >= 4 }) dice.sum() else 0,
            "Full House" to if (counts.contains(3) && counts.contains(2)) 25 else 0,
            "Small Straight" to if (hasSmallStraight(dice)) 30 else 0,
            "Large Straight" to if (hasLargeStraight(dice)) 40 else 0,
            "Yahtzee" to if (counts.any { it == 5 }) 50 else 0,
            "Chance" to dice.sum()
        )
        return options.filterIndexed { index, _ -> !usedOptions.getOrElse(index) { true } }
    }

    private fun hasSmallStraight(dice: List<Int>): Boolean {
        val set = dice.toSet()
        return set.containsAll(listOf(1,2,3,4)) || set.containsAll(listOf(2,3,4,5)) || set.containsAll(listOf(3,4,5,6))
    }

    private fun hasLargeStraight(dice: List<Int>): Boolean {
        val set = dice.toSet()
        return set == setOf(1,2,3,4,5) || set == setOf(2,3,4,5,6)
    }

    private fun getOptionIndex(name: String): Int {
        return when (name) {
            "Aces (1)" -> 0
            "Twos (2)" -> 1
            "Threes (3)" -> 2
            "Fours (4)" -> 3
            "Fives (5)" -> 4
            "Sixes (6)" -> 5
            "3 of a Kind" -> 6
            "4 of a Kind" -> 7
            "Full House" -> 8
            "Small Straight" -> 9
            "Large Straight" -> 10
            "Yahtzee" -> 11
            "Chance" -> 12
            else -> 0
        }
    }

    @Composable
    fun GameScreen() {
        val currentPlayer = players[currentPlayerIndex]
        val diceImages = listOf(
            R.drawable.dice_1, R.drawable.dice_2, R.drawable.dice_3,
            R.drawable.dice_4, R.drawable.dice_5, R.drawable.dice_6
        )

        val scoreLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->
            isLaunchingScores = false
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                val selectedOptionIndex = data?.getIntExtra("selectedOptionIndex", -1) ?: -1
                val points = data?.getIntExtra("points", 0) ?: 0
                val optionName = data?.getStringExtra("optionName") ?: ""
                if (selectedOptionIndex != -1) {
                    lastTurnScore = points
                    usedOptionName = optionName
                    currentPlayer.totalScore += points
                    currentPlayer.usedOptions[selectedOptionIndex] = true
                    currentPlayer.turnNumber++
                    nextTurnOrFinish()
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Jugador: ${currentPlayer.name}", style = MaterialTheme.typography.titleMedium)
            Text("Tiro ${throwNumber.coerceAtLeast(0)} de 3", style = MaterialTheme.typography.bodyMedium)
            Text(
                if (isAIList[currentPlayerIndex])
                    "Turno IA: ${currentPlayer.turnNumber} de $maxTurns"
                else
                    "Turno ${currentPlayer.turnNumber + 1} de $maxTurns",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.horizontalScroll(rememberScrollState())) {
                diceValues.forEachIndexed { index, value ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (throwNumber > 0) {
                            Image(
                                painter = painterResource(id = diceImages[value - 1]),
                                contentDescription = "Dado $value",
                                modifier = Modifier.size(60.dp).padding(4.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(60.dp))
                        }
                        Checkbox(
                            checked = saved[index],
                            onCheckedChange = { checked -> saved = saved.toMutableList().also { it[index] = checked } },
                            enabled = throwNumber > 0
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isAIList[currentPlayerIndex]) {
                Button(
                    onClick = {
                        if (throwNumber < 3 && currentPlayer.turnNumber < maxTurns) {
                            diceValues = diceValues.mapIndexed { index, value ->
                                if (!saved[index]) Random.nextInt(1, 7) else value
                            }
                            throwNumber++
                        }
                    },
                    enabled = throwNumber < 3 && currentPlayer.turnNumber < maxTurns
                ) {
                    Text("Lanzar Dados")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (!isLaunchingScores && throwNumber > 0 && currentPlayer.turnNumber < maxTurns) {
                            isLaunchingScores = true
                            val intent = Intent(this@GameActivity, PossibleScoresActivity::class.java)
                            intent.putExtra("diceValues", diceValues.toIntArray())
                            intent.putExtra("usedOptions", currentPlayer.usedOptions)
                            scoreLauncher.launch(intent)
                        }
                    },
                    enabled = throwNumber > 0 && currentPlayer.turnNumber < maxTurns
                ) {
                    Text("Posibles Combinaciones")
                }
            } else if (isAITurnComplete) {
                Text("IA eligió: $usedOptionName → $lastTurnScore pts")
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (!isNextTurnLaunching) {
                            isNextTurnLaunching = true
                            nextTurnOrFinish()
                        }
                    }
                ) {
                    Text("Siguiente Jugador")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (!isLaunchingCurrentScores) {
                        isLaunchingCurrentScores = true
                        val intent = Intent(this@GameActivity, CurrentScoreActivity::class.java)
                        intent.putExtra("lastTurnScore", lastTurnScore)
                        intent.putExtra("totalScore", currentPlayer.totalScore)
                        startActivity(intent)
                    }
                }
            ) {
                Text("Current Scores")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isLaunchingScores = false
        isLaunchingCurrentScores = false
        isNextTurnLaunching = false
        isFinishingGame = false
    }
}
