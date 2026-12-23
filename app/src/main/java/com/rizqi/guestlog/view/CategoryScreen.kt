package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.CategoryViewModel
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import kotlinx.coroutines.launch

@Composable
fun CategoryScreen(
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDto?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryDto?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadCategories()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(state.dialogSuccess) {
        if (state.dialogSuccess) {
            showFormDialog = false
            editingCategory = null
            viewModel.clearDialogState()
        }
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GuestLogBrandTopBar(
                onHelpClick = onHelpClick,
                onLogoutClick = { showLogoutDialog = true }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                PrototypeAddSquareButton(
                    onClick = {
                        viewModel.clearDialogState()
                        editingCategory = null
                        showFormDialog = true
                    },
                    contentDescription = "Tambah kategori"
                )
            }

            PrototypeSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari kategori acara"
            )

            when {
                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                state.errorMessage != null -> ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = viewModel::loadCategories,
                    modifier = Modifier.weight(1f)
                )
                state.categories.isEmpty() -> EmptyStateView(
                    title = "Belum ada kategori",
                    message = "Ketuk tombol + untuk menambah kategori acara baru.",
                    iconRes = R.drawable.ic_tags_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(state.categories, key = { _, c -> c.id }) { index, cat ->
                        val (tileColor, iconRes) = when (index % 3) {
                            0 -> PastelYellow to R.drawable.ic_party_popper
                            1 -> PastelPink to R.drawable.ic_heart
                            else -> PastelMint to R.drawable.ic_book_heart
                        }
                        PrototypeCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                PrototypePastelIconTile(
                                    iconRes = iconRes,
                                    containerColor = tileColor,
                                    iconTint = InkPrimary,
                                    size = 50.dp,
                                    iconSize = 24.dp,
                                    cornerRadius = 16.dp
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cat.namaKategori,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${cat.jumlahAcara} acara",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                    if (!cat.deskripsi.isNullOrBlank()) {
                                        Text(
                                            text = cat.deskripsi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PrototypeCircleIconButton(
                                        iconRes = R.drawable.ic_pencil_5838eb,
                                        contentDescription = "Ubah kategori",
                                        tint = VioletPrimary,
                                        onClick = {
                                            viewModel.clearDialogState()
                                            editingCategory = cat
                                            showFormDialog = true
                                        },
                                        modifier = Modifier.size(38.dp)
                                    )
                                    PrototypeCircleIconButton(
                                        iconRes = R.drawable.ic_trash2_b92d4b,
                                        contentDescription = "Hapus kategori",
                                        tint = CrimsonError,
                                        onClick = { deletingCategory = cat },
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        CategoryFormDialog(
            initial = editingCategory,
            isSubmitting = state.isSubmitting,
            dialogError = state.dialogError,
            fieldErrors = state.fieldErrors,
            onSave = { name, desc -> viewModel.saveCategory(editingCategory?.id, name, desc) },
            onDismiss = {
                showFormDialog = false
                editingCategory = null
                viewModel.clearDialogState()
            }
        )
    }

    deletingCategory?.let { cat ->
        ConfirmDeleteDialog(
            title = "Hapus kategori?",
            message = "Kategori \"${cat.namaKategori}\" akan dihapus permanen. Pastikan tidak ada acara yang menggunakannya.",
            onConfirm = {
                viewModel.deleteCategory(cat.id)
                deletingCategory = null
            },
            onDismiss = { deletingCategory = null }
        )
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutDialog = false
                val app = context.applicationContext as GuestLogApplication
                scope.launch {
                    app.container.authRepository.logout()
                    onLoggedOut()
                }
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun CategoryFormDialog(
    initial: CategoryDto?,
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.namaKategori.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.deskripsi.orEmpty()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = BgLavenderWhite,
        unfocusedContainerColor = BgLavenderWhite,
        focusedBorderColor = VioletPrimary,
        unfocusedBorderColor = BorderSoft
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initial == null) "Tambah kategori" else "Ubah kategori",
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama kategori") },
                    placeholder = { Text("Contoh: Resepsi") },
                    singleLine = true,
                    isError = fieldErrors["namaKategori"] != null,
                    supportingText = fieldErrors["namaKategori"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi (opsional)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!dialogError.isNullOrBlank()) {
                    Text(
                        text = dialogError,
                        color = CrimsonError,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, description) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) {
                Text(text = "Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = InkMuted)
            }
        }
    )
}
