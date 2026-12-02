package dev.pots.mobile.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Session
import dev.pots.mobile.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [SessionRepository] kept in the preferences file of the device. Only ids are stored: no names,
 * no amounts and no credentials.
 */
internal class DataStoreSessionRepository(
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
        // Only the session goes: the settings live in the same file and stay.
        store.edit { preferences ->
            preferences.remove(CustomerIdKey)
            preferences.remove(AccountIdKey)
        }
    }

    private companion object {
        val CustomerIdKey = stringPreferencesKey("customer_id")
        val AccountIdKey = stringPreferencesKey("account_id")
    }
}
