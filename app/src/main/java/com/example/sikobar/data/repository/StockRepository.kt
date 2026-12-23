package com.example.sikobar.data.repository

import com.example.sikobar.data.Dashboard
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.StockType
import com.example.sikobar.data.remote.ApiService
import com.example.sikobar.data.remote.StockBody

class StockRepository(private val api: ApiService) {

    suspend fun dashboard(): ApiResult<Dashboard> = apiCall({ api.dashboard() }) { it.toModel() }

    suspend fun history(): ApiResult<List<StockActivity>> =
        apiCall({ api.stockHistory() }) { list -> list.map { it.toModel() } }

    /** [date] berformat yyyy-MM-dd, atau null untuk hari ini. */
    suspend fun record(productId: Int, type: StockType, quantity: Int, note: String, date: String? = null): ApiResult<StockActivity> {
        val body = StockBody(productId, if (type == StockType.IN) "masuk" else "keluar", quantity, note.trim(), date)
        return apiCall({ api.recordStock(body) }) { it.toModel() }
    }
}
