package com.campus.inspection.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "inspection_settings")

class PreferencesRepository(private val context: Context) {

    private val inspectorKey = stringPreferencesKey("inspector_name")

    val inspectorName: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[inspectorKey].orEmpty()
    }

    suspend fun saveInspectorName(name: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[inspectorKey] = name.trim()
        }
    }
}
