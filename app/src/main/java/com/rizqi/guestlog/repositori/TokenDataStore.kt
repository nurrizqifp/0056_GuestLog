package com.rizqi.guestlog.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rizqi.guestlog.modeldata.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "guestlog_secure_session")

class TokenDataStore(private val context: Context) {
    private val keyAccessToken = stringPreferencesKey("enc_access_token")
    private val keyRefreshToken = stringPreferencesKey("enc_refresh_token")
    private val keyUserId = intPreferencesKey("user_id")
    private val keyUserName = stringPreferencesKey("user_name")
    private val keyUserEmail = stringPreferencesKey("user_email")
    private val keyUserRole = stringPreferencesKey("user_role")

    private val _sessionExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<Unit> = _sessionExpiredEvent.asSharedFlow()

    val sessionFlow: Flow<UserSession?> = context.authDataStore.data.map { prefs ->
        val encAccess = prefs[keyAccessToken] ?: return@map null
        val encRefresh = prefs[keyRefreshToken] ?: return@map null
        val userId = prefs[keyUserId] ?: return@map null
        val role = prefs[keyUserRole] ?: return@map null

        val accessToken = TokenCrypto.decrypt(encAccess) ?: return@map null
        val refreshToken = TokenCrypto.decrypt(encRefresh) ?: return@map null

        UserSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = userId,
            name = prefs[keyUserName].orEmpty(),
            email = prefs[keyUserEmail].orEmpty(),
            role = role
        )
    }

    fun getSessionSync(): UserSession? = runBlocking {
        sessionFlow.first()
    }

    suspend fun saveSession(session: UserSession) {
        val encAccess = TokenCrypto.encrypt(session.accessToken)
        val encRefresh = TokenCrypto.encrypt(session.refreshToken)
        context.authDataStore.edit { prefs ->
            prefs[keyAccessToken] = encAccess
            prefs[keyRefreshToken] = encRefresh
            prefs[keyUserId] = session.userId
            prefs[keyUserName] = session.name
            prefs[keyUserEmail] = session.email
            prefs[keyUserRole] = session.role
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        val encAccess = TokenCrypto.encrypt(accessToken)
        val encRefresh = TokenCrypto.encrypt(refreshToken)
        context.authDataStore.edit { prefs ->
            prefs[keyAccessToken] = encAccess
            prefs[keyRefreshToken] = encRefresh
        }
    }

    suspend fun clearSession() {
        context.authDataStore.edit { it.clear() }
    }

    suspend fun expireSession() {
        clearSession()
        _sessionExpiredEvent.tryEmit(Unit)
    }
}
