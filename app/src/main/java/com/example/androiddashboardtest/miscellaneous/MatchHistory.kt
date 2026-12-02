package com.example.androiddashboardtest.miscellaneous

import kotlin.collections.*


enum class GameResult{
    WIN,
    LOSS,
    DRAW
}

class MatchHistory(
    HistoryID: Int,
    val HistDate: String, // Date of the match
    val TimeTaken: String, // Time taken to complete the match
    val TurnsTaken: Int, // Number of turns taken to complete the match
    val Result: GameResult, // Result of the Match
    val GoingFirst: Boolean, // Whether the player who won the match went first
    val PlayerEnergyGained: Int, // Total Number of Energy the Player Used
    val PlayerEnergyUsed: Int, // Total Number of Energy the Player Lost
    val EnemyEnergyGained: Int, // Total Number of Energy the Enemy Used
    val EnemyEnergyUsed: Int, // Total Number of Energy the Enemy Lost
) {
    companion object{
        var HistID = 0 // Unique ID for each match
        fun setHistId(value:Int){
            HistID = value
        }

        fun createHistory(
            histDate: String,
            timeTaken: String,
            turnsTaken: Int,
            gameResult: GameResult,
            goingFirst: Boolean,
            playerEnergyGained: Int,
            playerEnergyUsed: Int,
            enemyEnergyGained: Int,
            enemyEnergyUsed: Int
        ) : MatchHistory{
            val childHistory = MatchHistory(
                HistID + 1,
                histDate,
                timeTaken,
                turnsTaken,
                gameResult,
                goingFirst,
                playerEnergyGained,
                playerEnergyUsed,
                enemyEnergyGained,
                enemyEnergyUsed,
            )
            HistID += 1

            return childHistory
        }
    }


    // Functions
    fun getHistory(): MatchHistory{
        return this
    }


}

val matchHistoryList = mutableListOf<MatchHistory>()

fun addMatchHistory(matchHistory: MatchHistory): Unit
{
      matchHistoryList.add(
          MatchHistory.createHistory(
              matchHistory.HistDate,
              matchHistory.TimeTaken,
              matchHistory.TurnsTaken,
              matchHistory.Result,
              matchHistory.GoingFirst,
              matchHistory.PlayerEnergyGained,
              matchHistory.PlayerEnergyUsed,
              matchHistory.EnemyEnergyGained,
              matchHistory.EnemyEnergyUsed
          )
      )
}