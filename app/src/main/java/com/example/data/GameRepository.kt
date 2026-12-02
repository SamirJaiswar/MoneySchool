package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class GameRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("moneyschool_game_prefs", Context.MODE_PRIVATE)
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val gameStateAdapter = moshi.adapter(GameState::class.java)

    fun hasSavedGame(): Boolean {
        return prefs.contains("saved_game_state")
    }

    fun saveGame(state: GameState) {
        try {
            val json = gameStateAdapter.toJson(state)
            prefs.edit().putString("saved_game_state", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadGame(): GameState? {
        val json = prefs.getString("saved_game_state", null) ?: return null
        return try {
            gameStateAdapter.fromJson(json)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun clearSavedGame() {
        prefs.edit().remove("saved_game_state").apply()
    }
}
