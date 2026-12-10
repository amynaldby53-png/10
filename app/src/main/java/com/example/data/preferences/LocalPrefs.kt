package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CurrencyCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "aldabai_prefs")

class LocalPrefs(private val context: Context) {
    private val currencyKey = stringPreferencesKey("preferred_currency")

    val preferredCurrency: Flow<CurrencyCode> = context.dataStore.data.map { prefs ->
        CurrencyCode.fromCode(prefs[currencyKey])
    }

    suspend fun setPreferredCurrency(currency: CurrencyCode) {
        context.dataStore.edit { prefs ->
            prefs[currencyKey] = currency.code
        }
    }
}
