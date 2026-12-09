package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val hewanId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = STATUS_TERSEDIA,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false,
    val snapshotAwal: String = ""
) {
    val isEditMode: Boolean get() = hewanId != null

    /** Sidik jari isi form, dipakai untuk mendeteksi perubahan yang belum disimpan. */
    val sidikJari: String
        get() = "$nama|$jenis|$tanggalLahir|$harga|$status"

    val adaPerubahan: Boolean get() = sidikJari != snapshotAwal

    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
        val JENIS_OPTIONS = listOf("Sapi", "Kambing", "Domba", "Ayam", "Bebek", "Kerbau", "Kuda")
    }
}

class HewanFormViewModel(
    private val repository: HewanRepository,
    private val hewanId: Int?
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState(hewanId = hewanId, isLoading = hewanId != null))
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    init {
        if (hewanId != null) loadExisting(hewanId)
    }

    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            when (val result = repository.getById(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        nama = result.data.nama,
                        jenis = result.data.jenis,
                        tanggalLahir = result.data.tanggalLahir.orEmpty(),
                        harga = result.data.harga.toString(),
                        status = result.data.status ?: HewanFormUiState.STATUS_TERSEDIA,
                        isLoading = false,
                        error = null
                    ).let { baru -> baru.copy(snapshotAwal = baru.sidikJari) }
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun onNamaChange(value: String) = _uiState.update { it.copy(nama = value, error = null) }

    fun onJenisChange(value: String) = _uiState.update { it.copy(jenis = value, error = null) }

    fun onTanggalLahirChange(isoDate: String) =
        _uiState.update { it.copy(tanggalLahir = isoDate, error = null) }

    fun onHargaChange(value: String) =
        _uiState.update { it.copy(harga = value.filter { c -> c.isDigit() }, error = null) }

    fun onStatusChange(value: String) = _uiState.update { it.copy(status = value, error = null) }

    fun save() {
        val state = _uiState.value
        val validationError = validate(state)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        val body = HewanRequest(
            nama = state.nama.trim(),
            jenis = state.jenis.trim(),
            tanggalLahir = state.tanggalLahir,
            harga = state.harga.toLongOrNull() ?: 0L,
            status = state.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val result = if (state.hewanId == null) {
                repository.create(body)
            } else {
                repository.update(state.hewanId, body)
            }

            when (result) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSaving = false, isSaved = true)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isSaving = false, error = result.message)
                }
            }
        }
    }

    fun onSavedHandled() = _uiState.update { it.copy(isSaved = false) }

    private fun validate(state: HewanFormUiState): String? {
        val harga = state.harga.toLongOrNull()
        return when {
            state.nama.isBlank() -> "Nama hewan wajib diisi"
            state.nama.trim().length > MAKS_NAMA -> "Nama hewan maksimal $MAKS_NAMA karakter"
            state.jenis.isBlank() -> "Jenis hewan wajib dipilih"
            state.jenis.trim().length > MAKS_JENIS -> "Jenis hewan maksimal $MAKS_JENIS karakter"
            state.tanggalLahir.isBlank() -> "Tanggal lahir wajib diisi"
            harga == null || harga <= 0L -> "Harga harus berupa angka lebih dari 0"
            harga > MAKS_HARGA -> "Harga terlalu besar, maksimal Rp 1.000.000.000"
            else -> null
        }
    }

    companion object {
        const val MAKS_NAMA = 100
        const val MAKS_JENIS = 50
        const val MAKS_HARGA = 1_000_000_000L

        fun factory(repository: HewanRepository, hewanId: Int?) = viewModelFactory {
            initializer { HewanFormViewModel(repository, hewanId) }
        }
    }
}
