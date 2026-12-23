package com.example.sikobar.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sikobar.data.Product
import com.example.sikobar.data.StockType
import com.example.sikobar.data.StoreInfo
import com.example.sikobar.data.repository.AuthRepository
import com.example.sikobar.data.repository.CashierRepository
import com.example.sikobar.data.repository.CategoryRepository
import com.example.sikobar.data.repository.ProductRepository
import com.example.sikobar.data.repository.StockRepository
import kotlinx.coroutines.launch

/** Login, registrasi, logout, dan akun sendiri. */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    val form = Submitter(viewModelScope)

    fun login(email: String, password: String) = form.submit({ repository.login(email, password) }) {}

    fun register(name: String, storeName: String, email: String, password: String) =
        form.submit({ repository.register(name, storeName, email, password) }) {}

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun updateProfile(name: String, email: String, store: StoreInfo?, onSuccess: (String) -> Unit) =
        form.submit({ repository.updateProfile(name, email, store) }, onSuccess)

    fun changePassword(old: String, new: String, onSuccess: (String) -> Unit) =
        form.submit({ repository.changePassword(old, new) }, onSuccess)
}

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {
    val products = Loader(viewModelScope) { repository.all() }
    val form = Submitter(viewModelScope)

    fun save(product: Product, photo: Uri?, onSuccess: (String) -> Unit) =
        form.submit({ repository.save(product, photo) }, onSuccess)
}

/** Satu ViewModel untuk setiap produk yang dibuka. */
class ProductDetailViewModel(private val productId: Int, private val repository: ProductRepository) : ViewModel() {
    val detail = Loader(viewModelScope) { repository.detail(productId) }
    val form = Submitter(viewModelScope)

    fun delete(onSuccess: (String) -> Unit) = form.submit({ repository.delete(productId) }, onSuccess)
}

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {
    val categories = Loader(viewModelScope) { repository.all() }
    val form = Submitter(viewModelScope)

    fun save(id: Int?, name: String, onSuccess: (String) -> Unit) =
        form.submit({ repository.save(id, name) }) { categories.load(); onSuccess(it) }

    fun delete(id: Int, onSuccess: (String) -> Unit) =
        form.submit({ repository.delete(id) }) { categories.load(); onSuccess(it) }
}

/** Dashboard, riwayat, dan pencatatan stok. */
class StockViewModel(private val repository: StockRepository) : ViewModel() {
    val dashboard = Loader(viewModelScope) { repository.dashboard() }
    val history = Loader(viewModelScope) { repository.history() }
    val form = Submitter(viewModelScope)

    fun record(productId: Int, type: StockType, quantity: Int, note: String, date: String?, onSuccess: (String) -> Unit) =
        form.submit({ repository.record(productId, type, quantity, note, date) }, onSuccess)
}

class CashierViewModel(private val repository: CashierRepository) : ViewModel() {
    val cashiers = Loader(viewModelScope) { repository.all() }
    val form = Submitter(viewModelScope)

    fun add(name: String, email: String, password: String, onSuccess: (String) -> Unit) =
        form.submit({ repository.add(name, email, password) }) { cashiers.load(); onSuccess(it) }

    fun deactivate(id: Int, onSuccess: (String) -> Unit) =
        form.submit({ repository.deactivate(id) }) { cashiers.load(); onSuccess(it) }

    fun activate(id: Int, onSuccess: (String) -> Unit) =
        form.submit({ repository.activate(id) }) { cashiers.load(); onSuccess(it) }
}
