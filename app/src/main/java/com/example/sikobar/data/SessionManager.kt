package com.example.sikobar.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore("sesi")

data class Session(val token: String, val user: User, val store: StoreInfo)

sealed interface SessionState {
    /** Sesi masih dibaca dari penyimpanan. */
    data object Loading : SessionState
    data class LoggedOut(val expired: Boolean = false) : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

/** Yang dibutuhkan interceptor jaringan, dipisah supaya mudah diuji. */
interface TokenProvider {
    val token: String?
    fun expire(rejectedToken: String)
}

/** Menyimpan token dan data pengguna di DataStore supaya tetap login setelah aplikasi ditutup. */
class SessionManager(private val context: Context) : TokenProvider {
    private val key = stringPreferencesKey("session")
    private val gson = Gson()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state = _state.asStateFlow()

    override val token: String?
        get() = (state.value as? SessionState.LoggedIn)?.session?.token

    init {
        scope.launch {
            val saved = runCatching {
                context.dataStore.data.first()[key]?.let { gson.fromJson(it, Session::class.java) }
            }.getOrNull()
            _state.value = if (saved != null) SessionState.LoggedIn(saved) else SessionState.LoggedOut()
        }
    }

    suspend fun save(session: Session) {
        context.dataStore.edit { it[key] = gson.toJson(session) }
        _state.value = SessionState.LoggedIn(session)
    }

    suspend fun clear() {
        _state.value = SessionState.LoggedOut()
        context.dataStore.edit { it.remove(key) }
    }

    /** Dipanggil saat server membalas 401. Diabaikan jika pengguna sudah login ulang dengan token baru. */
    override fun expire(rejectedToken: String) {
        if (token != rejectedToken) return
        _state.value = SessionState.LoggedOut(expired = true)
        scope.launch { context.dataStore.edit { it.remove(key) } }
    }
}
