//Luis Fernando Prieto Duarte Práctica 4
package com.example.prac5

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ScoreDao {
    @Query("SELECT * FROM ScoreEntity ORDER BY points DESC LIMIT 10")
    fun getTopScores(): List<ScoreEntity>

    @Insert
    fun insert(score: ScoreEntity)

    @Query("DELETE FROM ScoreEntity")
    fun deleteAll()

    @Query("SELECT * FROM ScoreEntity ORDER BY dateTime DESC LIMIT :numPlayers")
    fun getTopScoresByRecent(numPlayers: Int): List<ScoreEntity>

}
