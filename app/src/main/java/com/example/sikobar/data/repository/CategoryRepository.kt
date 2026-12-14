package com.example.sikobar.data.repository

import com.example.sikobar.data.Category
import com.example.sikobar.data.remote.ApiService
import com.example.sikobar.data.remote.CategoryBody

class CategoryRepository(private val api: ApiService) {

    suspend fun all(): ApiResult<List<Category>> =
        apiCall({ api.categories() }) { list -> list.map { it.toModel() } }

    suspend fun save(id: Int?, name: String): ApiResult<Category> {
        val body = CategoryBody(name.trim())
        return apiCall({ if (id == null) api.createCategory(body) else api.updateCategory(id, body) }) { it.toModel() }
    }

    suspend fun delete(id: Int): ApiResult<Unit> = apiAction { api.deleteCategory(id) }
}
