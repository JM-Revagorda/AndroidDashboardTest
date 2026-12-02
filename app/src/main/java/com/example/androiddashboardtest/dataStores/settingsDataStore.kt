package com.example.androiddashboardtest.dataStores

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/*
class SettingsRepository(private val context: Context) {
    private val dataStore = context.dataStore

    companion object{
        val TIME_LIMIT = intPreferencesKey("time_limit")
        val TURN_LIMIT = intPreferencesKey("turn_limit")
        val ENABLE_TURN_LIMIT = booleanPreferencesKey("enable_turn_limit")
        val ENABLE_TIME_LIMIT = booleanPreferencesKey("enable_time_limit")
    }

    suspend fun saveTimeLimit(timeLimit: Int){
        //TODO Fix Update Data to make it work for compose basing on the documentation
        dataStore.updateData { preferences ->
            preferences[TIME_LIMIT] = timeLimit
        }
    }
    suspend fun saveTurnLimit(turnLimit: Int){
        dataStore.edit { preferences ->
            preferences[TURN_LIMIT] = turnLimit
        }
    }

    suspend fun saveEnabledLimits(enableTurnLimit: Boolean, enableTimeLimit: Boolean){
        dataStore.edit{ preferences ->
            preferences[ENABLE_TURN_LIMIT] = enableTurnLimit
            preferences[ENABLE_TIME_LIMIT] = enableTimeLimit
        }
    }

    val timeLimitFlow: Flow<Int> = dataStore.data.map { preferences ->
        preferences[TIME_LIMIT] ?: 30
    }
    val turnLimitFlow: Flow<Int> = dataStore.data.map { preferences ->
        preferences[TURN_LIMIT] ?: 10
    }
}

//TODO Create a ViewModel to be utilized by my application
class SettingsViewModel(private val repository: SettingsRepository) : ViewModel(){
    val timeLimit: Flow<Int> = repository.timeLimitFlow
    val turnLimit: Flow<Int> = repository.turnLimitFlow
}
*/