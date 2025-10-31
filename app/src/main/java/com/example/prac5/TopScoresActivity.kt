//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class TopScoresActivity : ComponentActivity() {

    private lateinit var db: ScoreDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = ScoreDatabase.getDatabase(this)

        setContent {
            TopScoresScreen()
        }
    }

    @Composable
    fun TopScoresScreen() {
        var scores by remember { mutableStateOf(listOf<ScoreEntity>()) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            scores = withContext(Dispatchers.IO) {
                db.scoreDao().getTopScores()
                    .sortedByDescending { it.points }
                    .take(10)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                "Top Scores",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                itemsIndexed(scores) { index, score ->
                    val rank = index + 1

                    val cardColor = when(rank) {
                        1 -> Color(0xFFFFD700) // Oro
                        2 -> Color(0xFFC0C0C0) // Plata
                        3 -> Color(0xFFCD7F32) // Bronce
                        else -> Color(0xFFE3F2FD) // Color neutro
                    }

                    Card(
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Top $rank: ${score.playerName}",
                                    color = Color.Black,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    SimpleDateFormat(
                                        "dd/MM/yyyy HH:mm",
                                        Locale.getDefault()
                                    ).format(Date(score.dateTime)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.DarkGray
                                )
                            }
                            Text("${score.points} pts", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            db.scoreDao().deleteAll()
                            withContext(Dispatchers.Main) { scores = listOf() }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Borrar Scores")
                }

                Button(
                    onClick = { finish() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Regresar")
                }
            }
        }
    }
}
