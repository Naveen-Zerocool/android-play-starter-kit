package {{PACKAGE}}.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Key-value user preferences backed by DataStore. */
class UserPreferencesDataSource @Inject constructor(private val dataStore: DataStore<Preferences>) {
    val useDynamicColor: Flow<Boolean> = dataStore.data.map { it[USE_DYNAMIC_COLOR] ?: true }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        dataStore.edit { it[USE_DYNAMIC_COLOR] = enabled }
    }

    private companion object {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
    }
}
