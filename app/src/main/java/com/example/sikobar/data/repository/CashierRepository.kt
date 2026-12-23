package com.example.sikobar.data.repository

import com.example.sikobar.data.User
import com.example.sikobar.data.remote.ApiService
import com.example.sikobar.data.remote.CashierBody

class CashierRepository(private val api: ApiService) {

    suspend fun all(): ApiResult<List<User>> = apiCall({ api.cashiers() }) { list -> list.map { it.toModel() } }

    suspend fun add(name: String, email: String, password: String): ApiResult<User> =
        apiCall({ api.createCashier(CashierBody(name.trim(), email.trim(), password)) }) { it.toModel() }

    suspend fun deactivate(id: Int): ApiResult<User> = apiCall({ api.deactivateCashier(id) }) { it.toModel() }

    suspend fun activate(id: Int): ApiResult<User> = apiCall({ api.activateCashier(id) }) { it.toModel() }
}
