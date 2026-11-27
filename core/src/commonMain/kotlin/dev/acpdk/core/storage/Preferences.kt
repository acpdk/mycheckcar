package dev.acpdk.core.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath
import androidx.datastore.preferences.core.Preferences as Stored

public class Preferences internal constructor(private val store: DataStore<Stored>) {
    public fun <T> value(key: PreferenceKey<T>): Flow<T> =
        store.data
            .map { stored -> stored[stringPreferencesKey(key.name)]?.let(key.decode) ?: key.default }
            .distinctUntilChanged()

    public suspend fun <T> set(key: PreferenceKey<T>, value: T) {
        store.edit { it[stringPreferencesKey(key.name)] = key.encode(value) }
    }

    public companion object {
        public fun at(path: String): Preferences =
            Preferences(PreferenceDataStoreFactory.createWithPath(produceFile = { path.toPath() }))
    }
}
