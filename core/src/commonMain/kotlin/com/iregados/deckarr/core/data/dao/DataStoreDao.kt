package com.iregados.deckarr.core.data.dao


import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreDao(
    private val dataStore: DataStore<Preferences>
) {

    suspend fun saveString(key: String, data: String) {
        val prefKey = stringPreferencesKey(key)
        dataStore.edit { preferences ->
            preferences[prefKey] = data
        }
    }

    suspend fun saveStrings(values: Map<String, String>) {
        dataStore.edit { preferences ->
            values.forEach { (key, data) ->
                preferences[stringPreferencesKey(key)] = data
            }
        }
    }

    suspend fun saveLong(key: String, data: Long) {
        val prefKey = longPreferencesKey(key)
        dataStore.edit { preferences ->
            preferences[prefKey] = data
        }
    }

    suspend fun removeKeys(
        stringKeys: Collection<String> = emptyList(),
        longKeys: Collection<String> = emptyList(),
    ) {
        dataStore.edit { preferences ->
            stringKeys.forEach { key ->
                preferences.remove(stringPreferencesKey(key))
            }
            longKeys.forEach { key ->
                preferences.remove(longPreferencesKey(key))
            }
        }
    }

    fun getString(key: String): Flow<String?> {
        val prefKey = stringPreferencesKey(key)

        return dataStore.data
            .map { preferences ->
                preferences[prefKey]
            }
    }

    fun getStrings(vararg keys: String): Flow<Map<String, String?>> {
        val prefKeys = keys.associateWith { stringPreferencesKey(it) }
        return dataStore.data.map { preferences ->
            prefKeys.mapValues { (_, prefKey) -> preferences[prefKey] }
        }
    }

    fun getLong(key: String): Flow<Long?> {
        val prefKey = longPreferencesKey(key)
        return dataStore.data
            .map { preferences ->
                preferences[prefKey]
            }
    }
}