package com.example.ternakku.ui.hewan

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.util.Formatters
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    viewModel: HewanFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDiscardDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = state.adaPerubahan && !state.isSaving) {
        showDiscardDialog = true
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            viewModel.onSavedHandled()
            onSaved()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "Ubah Data Ternak" else "Tambah Ternak",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = {
                            if (state.adaPerubahan && !state.isSaving) {
                                showDiscardDialog = true
                            } else {
                                onBack()
                            }
                        },
                        enabled = !state.isSaving
                    ) {
                        Text("← Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingBox(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            if (state.error != null) {
                ErrorBanner(message = state.error!!)
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = state.nama,
                onValueChange = viewModel::onNamaChange,
                label = { Text("Nama Hewan") },
                placeholder = { Text("contoh: Sapi Limousin A") },
                singleLine = true,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Jenis Hewan",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HewanFormUiState.JENIS_OPTIONS.take(3).forEach { jenis ->
                    FilterChip(
                        selected = state.jenis.equals(jenis, ignoreCase = true),
                        onClick = { viewModel.onJenisChange(jenis) },
                        label = { Text(jenis) },
                        enabled = !state.isSaving
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HewanFormUiState.JENIS_OPTIONS.drop(3).forEach { jenis ->
                    FilterChip(
                        selected = state.jenis.equals(jenis, ignoreCase = true),
                        onClick = { viewModel.onJenisChange(jenis) },
                        label = { Text(jenis) },
                        enabled = !state.isSaving
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.jenis,
                onValueChange = viewModel::onJenisChange,
                label = { Text("Jenis (bisa diisi manual)") },
                singleLine = true,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = Formatters.formatDisplayDate(state.tanggalLahir),
                onValueChange = {},
                label = { Text("Tanggal Lahir") },
                readOnly = true,
                enabled = false,
                trailingIcon = {
                    TextButton(
                        onClick = {
                            showDatePicker(
                                context = context,
                                initialIso = state.tanggalLahir,
                                onDateSelected = viewModel::onTanggalLahirChange
                            )
                        },
                        enabled = !state.isSaving
                    ) {
                        Text("Pilih")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.harga,
                onValueChange = viewModel::onHargaChange,
                label = { Text("Harga (Rp)") },
                placeholder = { Text("contoh: 15000000") },
                singleLine = true,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                supportingText = {
                    val harga = state.harga.toLongOrNull()
                    if (harga != null && harga > 0) {
                        Text(Formatters.formatRupiah(harga))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Status",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.status == HewanFormUiState.STATUS_TERSEDIA,
                    onClick = { viewModel.onStatusChange(HewanFormUiState.STATUS_TERSEDIA) },
                    label = { Text("Tersedia") },
                    enabled = !state.isSaving
                )
                FilterChip(
                    selected = state.status == HewanFormUiState.STATUS_TERJUAL,
                    onClick = { viewModel.onStatusChange(HewanFormUiState.STATUS_TERJUAL) },
                    label = { Text("Terjual") },
                    enabled = !state.isSaving
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = viewModel::save,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (state.isEditMode) "Simpan Perubahan" else "Simpan Data",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Buang perubahan?") },
            text = { Text("Isian yang belum disimpan akan hilang.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text("Buang", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Lanjut mengisi") }
            }
        )
    }
}

private fun showDatePicker(
    context: android.content.Context,
    initialIso: String,
    onDateSelected: (String) -> Unit
) {
    val calendar = Calendar.getInstance()
    Formatters.toMillis(initialIso)?.let { calendar.timeInMillis = it }

    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selected = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
            }
            onDateSelected(Formatters.toIsoDate(selected.timeInMillis))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.maxDate = System.currentTimeMillis()
    }.show()
}
