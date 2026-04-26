package com.yuzubaby.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yuzubaby.app.data.model.BabyInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val BABY_NAME = stringPreferencesKey("baby_name")
        val BIRTH_DATE = longPreferencesKey("birth_date")
        val DARK_MODE = stringPreferencesKey("dark_mode") // "system", "on", "off"
    }

    val babyName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.BABY_NAME] ?: "宝宝"
    }

    val birthDate: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.BIRTH_DATE]
    }

    val darkMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: "system"
    }

    val babyInfo: Flow<BabyInfo> = context.dataStore.data.map { prefs ->
        BabyInfo(
            name = prefs[Keys.BABY_NAME] ?: "宝宝",
            birthDate = prefs[Keys.BIRTH_DATE]
        )
    }

    suspend fun saveBabyInfo(name: String, birthDate: Long?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BABY_NAME] = name
            if (birthDate != null) {
                prefs[Keys.BIRTH_DATE] = birthDate
            } else {
                prefs.remove(Keys.BIRTH_DATE)
            }
        }
    }

    suspend fun setDarkMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = mode
        }
    }
}
