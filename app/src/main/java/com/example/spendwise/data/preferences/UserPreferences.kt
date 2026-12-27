package com.example.spendwise.data.preferences
import kotlinx.coroutines.flow.Flow
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
private val Context.dataStore by preferencesDataStore(
    name = "user_preferences"
)

class UserPreferences(
    private val context: Context
) {

    companion object {
        private val CURRENCY =
            stringPreferencesKey("currency")

        private val NOTIFICATIONS =
            booleanPreferencesKey("notifications_enabled")


    }

    val currency: Flow<String> =
        context.dataStore.data.map { preferences ->
            preferences[CURRENCY] ?: "INR"
        }

    val notificationsEnabled: Flow<Boolean> =
        context.dataStore.data.map { preferences ->
            preferences[NOTIFICATIONS] ?: true
        }






    suspend fun setCurrency(currency: String) {
        context.dataStore.edit { preferences ->
            preferences[CURRENCY] = currency
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS] = enabled
        }
    }
}