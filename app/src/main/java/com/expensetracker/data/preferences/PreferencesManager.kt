package com.expensetracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        private val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        private val STARTING_BALANCE = doublePreferencesKey("starting_balance")
    }

    val currencySymbol: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[CURRENCY_SYMBOL] ?: "\u20B9"
    }

    val startingBalance: Flow<Double> = context.dataStore.data.map { preferences ->
        preferences[STARTING_BALANCE] ?: 0.0
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { preferences ->
            preferences[CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun setStartingBalance(balance: Double) {
        context.dataStore.edit { preferences ->
            preferences[STARTING_BALANCE] = balance
        }
    }
}
