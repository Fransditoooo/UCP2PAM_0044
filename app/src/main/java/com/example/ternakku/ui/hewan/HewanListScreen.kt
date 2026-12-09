package com.example.ternakku.ui.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    viewModel: HewanListViewModel,
    username: String,
    onAddClick: () -> Unit,
    onItemClick: (HewanDto) -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<HewanDto?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (message != null) {
            viewModel.onSnackbarShown()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Daftar Ternak",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (username.isBlank()) "Halo!" else "Halo, $username",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showLogoutDialog = true }) { Text("Keluar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Text("＋", style = MaterialTheme.typography.titleLarge) },
                text = { Text("Tambah") }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            SummaryRow(
                tersedia = state.totalTersedia,
                terjual = state.totalTerjual,
                totalNilai = state.totalNilai
            )

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Cari nama atau jenis ternak") },
                leadingIcon = { Text("🔍") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            FilterStatusRow(
                selectedFilter = state.statusFilter,
                onFilterSelected = viewModel::onStatusFilterChange,
                selectedSort = state.sortBy,
                onSortSelected = viewModel::onSortChange
            )

            if (state.items.isNotEmpty()) {
                Text(
                    text = "Menampilkan ${state.jumlahTampil} dari ${state.items.size} ternak",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }

            if (state.error != null) {
                ErrorBanner(
                    message = state.error!!,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    onRetry = { viewModel.load() }
                )
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.load(isRefresh = true) },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.isLoading -> LoadingBox()

                    state.visibleItems.isEmpty() -> LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            EmptyState(
                                emoji = if (state.searchQuery.isBlank()) "🐮" else "🔍",
                                title = if (state.searchQuery.isBlank()) {
                                    "Belum ada data ternak"
                                } else {
                                    "Tidak ditemukan"
                                },
                                description = if (state.searchQuery.isBlank()) {
                                    "Tekan tombol Tambah untuk mencatat hewan ternak pertama kamu."
                                } else {
                                    "Coba kata kunci lain untuk mencari data ternak."
                                },
                                actionLabel = if (state.searchQuery.isBlank()) "Tambah Data" else null,
                                onAction = if (state.searchQuery.isBlank()) onAddClick else null
                            )
                        }
                    }

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = state.visibleItems, key = { it.id }) { hewan ->
                            HewanCard(
                                hewan = hewan,
                                isDeleting = state.deletingId == hewan.id,
                                onClick = { onItemClick(hewan) },
                                onDeleteClick = { pendingDelete = hewan }
                            )
                        }
                    }
                }
            }
        }
    }

    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus data ternak?") },
            text = {
                Text("Data \"${target.nama}\" akan dihapus permanen dan tidak dapat dikembalikan.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Batal") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu login lagi untuk mengelola data ternak.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Keluar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun FilterStatusRow(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    selectedSort: String,
    onSortSelected: (String) -> Unit
) {
    val pilihanFilter = listOf(
        HewanListUiState.FILTER_SEMUA to "Semua",
        HewanListUiState.FILTER_TERSEDIA to "Tersedia",
        HewanListUiState.FILTER_TERJUAL to "Terjual"
    )
    val pilihanUrut = listOf(
        HewanListUiState.SORT_TERBARU to "Terbaru",
        HewanListUiState.SORT_NAMA to "Nama",
        HewanListUiState.SORT_HARGA to "Harga"
    )
    var menuTerbuka by remember { mutableStateOf(false) }
    val labelUrut = pilihanUrut.firstOrNull { it.first == selectedSort }?.second ?: "Terbaru"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        pilihanFilter.forEach { (nilai, label) ->
            FilterChip(
                selected = selectedFilter == nilai,
                onClick = { onFilterSelected(nilai) },
                label = { Text(label) }
            )
        }

        Spacer(Modifier.weight(1f))

        Box {
            TextButton(onClick = { menuTerbuka = true }) {
                Text("Urut: $labelUrut", style = MaterialTheme.typography.labelLarge)
            }
            DropdownMenu(expanded = menuTerbuka, onDismissRequest = { menuTerbuka = false }) {
                pilihanUrut.forEach { (nilai, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onSortSelected(nilai)
                            menuTerbuka = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(tersedia: Int, terjual: Int, totalNilai: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryCard(
            label = "Tersedia",
            value = tersedia.toString(),
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            label = "Terjual",
            value = terjual.toString(),
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            label = "Nilai Stok",
            value = Formatters.formatRupiah(totalNilai),
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun HewanCard(
    hewan: HewanDto,
    isDeleting: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = Formatters.emojiFor(hewan.jenis),
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(status = hewan.status)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(hewan.jenis)
                        Formatters.umur(hewan.tanggalLahir)?.let { append(" • ").append(it) }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = Formatters.formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (isDeleting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            } else {
                TextButton(onClick = onDeleteClick) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
