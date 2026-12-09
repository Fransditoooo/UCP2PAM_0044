package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val items: List<HewanDto> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null,
    val deletingId: Int? = null,
    val searchQuery: String = "",
    val statusFilter: String = FILTER_SEMUA,
    val sortBy: String = SORT_TERBARU
) {
    val visibleItems: List<HewanDto>
        get() {
            val query = searchQuery.trim()
            return items.filter { item ->
                val cocokKataKunci = query.isEmpty() ||
                    item.nama.contains(query, ignoreCase = true) ||
                    item.jenis.contains(query, ignoreCase = true)
                val cocokStatus = when (statusFilter) {
                    FILTER_TERSEDIA -> item.status != "terjual"
                    FILTER_TERJUAL -> item.status == "terjual"
                    else -> true
                }
                cocokKataKunci && cocokStatus
            }.sortedWith(comparator)
        }

    private val comparator: Comparator<HewanDto>
        get() = when (sortBy) {
            SORT_NAMA -> compareBy { it.nama.lowercase() }
            SORT_HARGA -> compareByDescending { it.harga }
            else -> compareByDescending { it.id }
        }

    val totalTersedia: Int get() = items.count { it.status != "terjual" }
    val totalTerjual: Int get() = items.count { it.status == "terjual" }
    val totalNilai: Long get() = items.filter { it.status != "terjual" }.sumOf { it.harga }

    /** Jumlah data yang sedang ditampilkan dibanding seluruh data. */
    val jumlahTampil: Int get() = visibleItems.size

    companion object {
        const val FILTER_SEMUA = "semua"
        const val FILTER_TERSEDIA = "tersedia"
        const val FILTER_TERJUAL = "terjual"

        const val SORT_TERBARU = "terbaru"
        const val SORT_NAMA = "nama"
        const val SORT_HARGA = "harga"
    }
}

class HewanListViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(isRefresh: Boolean = false) {
        if (_uiState.value.isLoading && !isRefresh) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.items.isEmpty(),
                    isRefreshing = isRefresh,
                    error = null
                )
            }
            when (val result = repository.getAll()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        items = result.data,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = describe(result)
                    )
                }
            }
        }
    }

    fun onSearchChange(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun onStatusFilterChange(filter: String) =
        _uiState.update { it.copy(statusFilter = filter) }

    fun onSortChange(sort: String) = _uiState.update { it.copy(sortBy = sort) }

    fun delete(id: Int) {
        if (_uiState.value.deletingId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deletingId = id) }
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _uiState.update { state ->
                    state.copy(
                        items = state.items.filterNot { it.id == id },
                        deletingId = null,
                        snackbarMessage = "Data hewan berhasil dihapus"
                    )
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(deletingId = null, snackbarMessage = result.message)
                }
            }
        }
    }

    fun onSnackbarShown() = _uiState.update { it.copy(snackbarMessage = null) }

    /** Pesan error yang lebih jelas untuk status HTTP tertentu. */
    private fun describe(error: ApiResult.Error): String = when (error.code) {
        401, 403 -> "Sesi berakhir, silakan login kembali"
        404 -> "Data ternak tidak ditemukan"
        else -> error.message
    }

    companion object {
        fun factory(repository: HewanRepository) = viewModelFactory {
            initializer { HewanListViewModel(repository) }
        }
    }
}
