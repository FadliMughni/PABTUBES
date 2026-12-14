package com.example.sikobar.data.repository

import com.example.sikobar.data.Session
import com.example.sikobar.data.SessionManager
import com.example.sikobar.data.SessionState
import com.example.sikobar.data.StoreInfo
import com.example.sikobar.data.remote.ApiResponse
import com.example.sikobar.data.remote.ApiService
import com.example.sikobar.data.remote.LoginBody
import com.example.sikobar.data.remote.PasswordBody
import com.example.sikobar.data.remote.ProfileBody
import com.example.sikobar.data.remote.RegisterBody
import com.example.sikobar.data.remote.SessionDto
import com.example.sikobar.data.remote.UserDto
import kotlinx.coroutines.withTimeoutOrNull

class AuthRepository(private val api: ApiService, private val session: SessionManager) {

    suspend fun login(email: String, password: String): ApiResult<Session> =
        startSession { api.login(LoginBody(email.trim(), password)) }

    suspend fun register(name: String, storeName: String, email: String, password: String): ApiResult<Session> =
        startSession { api.register(RegisterBody(name.trim(), storeName.trim(), email.trim(), password, password)) }

    /** Sesi di HP tetap dihapus walaupun server tidak terjangkau. */
    suspend fun logout() {
        withTimeoutOrNull(3_000) { apiAction { api.logout() } }
        session.clear()
    }

    /** [store] null untuk kasir, karena data toko hanya bisa diubah Pemilik. */
    suspend fun updateProfile(name: String, email: String, store: StoreInfo?): ApiResult<Unit> {
        val body = ProfileBody(
            nama = name.trim(),
            email = email.trim(),
            namaToko = store?.name?.trim(),
            alamat = store?.address?.trim(),
            telepon = store?.phone?.trim()
        )
        val result = apiCall({ api.updateProfile(body) }) { it }
        if (result !is ApiResult.Success) return result as ApiResult.Failure
        (session.state.value as? SessionState.LoggedIn)?.let { session.save(result.data.toSession(it.session.token)) }
        return ApiResult.Success(Unit, result.message)
    }

    suspend fun changePassword(old: String, new: String): ApiResult<Unit> =
        apiAction { api.updatePassword(PasswordBody(old, new, new)) }

    private suspend fun startSession(call: suspend () -> ApiResponse<SessionDto>): ApiResult<Session> {
        val result = apiCall(call) { it.user.toSession(it.token) }
        if (result is ApiResult.Success) session.save(result.data)
        return result
    }

    private fun UserDto.toSession(token: String) = Session(token, toModel(), toko?.toModel() ?: StoreInfo("-"))
}
