package com.example.sikobar.data

import android.content.Context
import com.example.sikobar.BuildConfig
import com.example.sikobar.data.remote.ApiService
import com.example.sikobar.data.remote.createApiService
import com.example.sikobar.data.repository.AuthRepository
import com.example.sikobar.data.repository.CashierRepository
import com.example.sikobar.data.repository.CategoryRepository
import com.example.sikobar.data.repository.PhotoEncoder
import com.example.sikobar.data.repository.ProductRepository
import com.example.sikobar.data.repository.StockRepository

/** Membuat objek yang dipakai bersama oleh semua ViewModel. */
class AppContainer(context: Context) {
    val session = SessionManager(context)
    private val api: ApiService = createApiService(BuildConfig.API_URL, session)

    val auth = AuthRepository(api, session)
    val products = ProductRepository(api, PhotoEncoder(context))
    val categories = CategoryRepository(api)
    val stock = StockRepository(api)
    val cashiers = CashierRepository(api)
}
