//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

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
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlayerSelectionScreen(activity = this) { playerNames, isAIList ->
                val playersIntent = Intent(this, GameActivity::class.java).apply {
                    putStringArrayListExtra("playerNames", ArrayList(playerNames))
                    putExtra("isAIList", isAIList.toBooleanArray())
                }
                startActivity(playersIntent)
            }
        }
    }
}

@Composable
fun PlayerSelectionScreen(
    activity: ComponentActivity,
    onStartGame: (List<String>, List<Boolean>) -> Unit
) {
    var numPlayers by rememberSaveable { mutableStateOf(1) }
    val scrollState = rememberScrollState()
    val playerNames = rememberSaveable { mutableStateListOf("", "", "", "") }
    val isAIList = rememberSaveable { mutableStateListOf(false, false, false, false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .height(120.dp)
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Selecciona número de jugadores", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            for (i in 1..4) {
                Button(onClick = { numPlayers = i }) {
                    Text("$i")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        for (i in 0 until numPlayers) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = playerNames[i],
                    onValueChange = { playerNames[i] = it },
                    label = { Text("Nombre jugador ${i + 1}") },
                    singleLine = true,
                    enabled = !isAIList[i],
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Checkbox(
                    checked = isAIList[i],
                    onCheckedChange = { checked ->
                        isAIList[i] = checked
                        if (checked) {
                            playerNames[i] = "IA ${i + 1}" 
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (numPlayers > 0) {
            Button(
                onClick = { onStartGame(playerNames.take(numPlayers), isAIList.take(numPlayers)) },
                enabled = playerNames.take(numPlayers).all { it.isNotBlank() }
            ) {
                Text("Iniciar Juego")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { activity.startActivity(Intent(activity, TopScoresActivity::class.java)) }
            ) {
                Text("Ver Top Scores")
            }
        }
    }
}
