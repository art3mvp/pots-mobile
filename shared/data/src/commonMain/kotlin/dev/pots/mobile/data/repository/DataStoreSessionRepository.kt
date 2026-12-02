package dev.pots.mobile.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

/**
 * [SessionRepository] kept in a preferences file on the device. Only ids are stored: no names,
 * no amounts and no credentials.
 */
class DataStoreSessionRepository internal constructor(
    private val store: DataStore<Preferences>,
) : SessionRepository {
    override val session: Flow<Session?> =
        store.data.map { preferences ->
            val customerId = preferences[CustomerIdKey]
            val accountId = preferences[AccountIdKey]
            if (customerId == null || accountId == null) null else Session(CustomerId(customerId), AccountId(accountId))
        }

    override suspend fun start(session: Session) {
        store.edit { preferences ->
            preferences[CustomerIdKey] = session.customerId.value
            preferences[AccountIdKey] = session.accountId.value
        }
    }

    override suspend fun end() {
        store.edit { it.clear() }
    }

    companion object {
        private val CustomerIdKey = stringPreferencesKey("customer_id")
        private val AccountIdKey = stringPreferencesKey("account_id")

        /**
         * Opens the session file. Call it once per file: two stores on the same file corrupt it.
         *
         * @param filePath absolute path of the file; its name must end in `.preferences_pb`.
         */
        fun create(filePath: String): DataStoreSessionRepository =
            DataStoreSessionRepository(PreferenceDataStoreFactory.createWithPath { filePath.toPath() })
    }
}
