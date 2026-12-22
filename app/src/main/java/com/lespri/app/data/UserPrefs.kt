package com.lespri.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "lespri_prefs")

class UserPrefs(private val context: Context) {
    private val KEY_DISCLOSURE = booleanPreferencesKey("tanya_ai_disclosure_accepted")

    val disclosureAccepted: Flow<Boolean> = context.dataStore.data.map { it[KEY_DISCLOSURE] ?: false }

    suspend fun setDisclosureAccepted(value: Boolean) {
        context.dataStore.edit { it[KEY_DISCLOSURE] = value }
    }
}
