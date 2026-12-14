package com.example.sikobar.ui

import com.example.sikobar.data.repository.ApiResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Keadaan data di layar: memuat, berhasil ([data] terisi), atau gagal ([error] terisi). */
data class UiState<out T>(val loading: Boolean = true, val data: T? = null, val error: String? = null)

/** Keadaan formulir: sedang menyimpan, pesan umum, dan pesan server per kolom. */
data class FormState(
    val saving: Boolean = false,
    val message: String? = null,
    val errors: Map<String, String> = emptyMap()
)

/** Memuat data dari repository. Data lama tetap tampil selama dimuat ulang. */
class Loader<T>(private val scope: CoroutineScope, private val fetch: suspend () -> ApiResult<T>) {
    private val _state = MutableStateFlow(UiState<T>())
    val state = _state.asStateFlow()
    private var job: Job? = null

    fun load() {
        job?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        job = scope.launch {
            _state.value = when (val result = fetch()) {
                is ApiResult.Success -> UiState(loading = false, data = result.data)
                is ApiResult.Failure -> UiState(loading = false, error = result.message)
            }
        }
    }
}

/** Mengirim formulir. Ketukan kedua diabaikan selama yang pertama belum selesai. */
class Submitter(private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(FormState())
    val state = _state.asStateFlow()

    fun <T> submit(call: suspend () -> ApiResult<T>, onSuccess: (message: String) -> Unit) {
        if (_state.value.saving) return
        _state.value = FormState(saving = true)
        scope.launch {
            when (val result = call()) {
                is ApiResult.Success -> {
                    _state.value = FormState()
                    onSuccess(result.message)
                }
                is ApiResult.Failure -> _state.value = FormState(message = result.message, errors = result.fieldErrors)
            }
        }
    }

    fun reset() {
        if (!_state.value.saving) _state.value = FormState()
    }
}
