package com.nisha.phishtrapx.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "phishtrap_session")

class SessionManager(private val context: Context) {

    companion object {
        val TOKEN_KEY = stringPreferencesKey("jwt_token")

        val VT_KEY = stringPreferencesKey("vt_key")
        val GSB_KEY = stringPreferencesKey("gsb_key")
        val ABUSE_KEY = stringPreferencesKey("abuse_key")
        val ML_KEY = stringPreferencesKey("ml_key")
    }

    val getToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { pref ->
            pref.clear()
        }
    }

    // ---- SAVE API KEYS ----
    suspend fun saveApiKeys(vt: String, gsb: String, abuse: String, ml: String) {
        context.dataStore.edit { prefs ->
            prefs[VT_KEY] = vt
            prefs[GSB_KEY] = gsb
            prefs[ABUSE_KEY] = abuse
            prefs[ML_KEY] = ml
        }
    }

    // ---- READ API KEYS ----
    val getVTKey: Flow<String?> = context.dataStore.data.map { it[VT_KEY] }
    val getGSBKey: Flow<String?> = context.dataStore.data.map { it[GSB_KEY] }
    val getAbuseKey: Flow<String?> = context.dataStore.data.map { it[ABUSE_KEY] }
    val getMLKey: Flow<String?> = context.dataStore.data.map { it[ML_KEY] }
}