package com.example.kavyakanaja4.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.kavyakanaja4.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.kavyaDataStore: DataStore<Preferences> by preferencesDataStore(name = "kavyakanaja")

class AppPreferences(private val context: Context) {
    val session: Flow<UserSession> = context.kavyaDataStore.data.map { prefs ->
        UserSession(
            isLoading = false,
            isLoggedIn = prefs[LOGGED_IN] == true,
            name = prefs[NAME].orEmpty(),
            email = prefs[EMAIL].orEmpty(),
            favoritePoemIds = prefs[FAVORITES]?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty(),
            darkMode = prefs[DARK_MODE] == true
        )
    }

    suspend fun createAccount(name: String, email: String, password: String) {
        context.kavyaDataStore.edit { prefs ->
            prefs[NAME] = name.trim()
            prefs[EMAIL] = email.trim()
            prefs[PASSWORD_HASH] = password.sha256()
            prefs[LOGGED_IN] = true
        }
    }

    suspend fun login(email: String, password: String): Boolean {
        var success = false
        context.kavyaDataStore.edit { prefs ->
            success = prefs[EMAIL] == email.trim() && prefs[PASSWORD_HASH] == password.sha256()
            if (success) prefs[LOGGED_IN] = true
        }
        return success
    }

    suspend fun logout() {
        context.kavyaDataStore.edit { it[LOGGED_IN] = false }
    }

    suspend fun saveFavorites(ids: Set<String>) {
        context.kavyaDataStore.edit { it[FAVORITES] = ids.joinToString(",") }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.kavyaDataStore.edit { it[DARK_MODE] = enabled }
    }

    private fun String.sha256(): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(trim().toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
        val PASSWORD_HASH = stringPreferencesKey("password_hash")
        val LOGGED_IN = booleanPreferencesKey("logged_in")
        val FAVORITES = stringPreferencesKey("favorites")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }
}
