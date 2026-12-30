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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.MintText
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.UserViewModel

@Composable
fun UserScreen(
    onHelpClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UserViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var deactivatingUser by remember { mutableStateOf<UserDto?>(null) }
    var deletingUser by remember { mutableStateOf<UserDto?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadUsers()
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
            showCreateDialog = false
            editingUser = null
            viewModel.clearDialogState()
        }
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GuestLogBrandTopBar(
                onHelpClick = onHelpClick,
                onLogoutClick = onLogoutClick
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
                    text = "Akun mempelai",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                PrototypeAddSquareButton(
                    onClick = {
                        viewModel.clearDialogState()
                        showCreateDialog = true
                    },
                    contentDescription = "Tambah akun mempelai"
                )
            }

            PrototypeSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari nama atau email"
            )

            PrototypeSegmentedTab(
                options = listOf(
                    null to "Semua",
                    "MENUNGGU_AKTIVASI" to "Menunggu",
                    "AKTIF" to "Aktif",
                    "NONAKTIF" to "Nonaktif"
                ),
                selected = state.selectedStatus,
                onSelect = viewModel::onStatusFilterChange
            )

            when {
                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                state.errorMessage != null -> ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = viewModel::loadUsers,
                    modifier = Modifier.weight(1f)
                )
                state.users.isEmpty() -> EmptyStateView(
                    title = "Tidak ada akun",
                    message = if (state.selectedStatus == null) {
                        "Belum ada akun mempelai terdaftar."
                    } else {
                        "Belum ada akun mempelai pada status ini."
                    },
                    iconRes = R.drawable.ic_users_round_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.users, key = { it.id }) { user ->
                        UserAccountCard(
                            user = user,
                            onActivate = { viewModel.quickUpdateStatus(user.id, "AKTIF") },
                            onDeactivate = { deactivatingUser = user },
                            onEdit = {
                                viewModel.clearDialogState()
                                editingUser = user
                            },
                            onDelete = { deletingUser = user }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateUserDialog(
            isSubmitting = state.isSubmitting,
            dialogError = state.dialogError,
            fieldErrors = state.fieldErrors,
            onClearFieldError = viewModel::clearFieldError,
            onSave = viewModel::createMempelaiUser,
            onDismiss = {
                showCreateDialog = false
                viewModel.clearDialogState()
            }
        )
    }

    editingUser?.let { user ->
        EditUserDialog(
            user = user,
            isSubmitting = state.isSubmitting,
            dialogError = state.dialogError,
            fieldErrors = state.fieldErrors,
            onClearFieldError = viewModel::clearFieldError,
            onSave = { name, email, status ->
                viewModel.updateUser(user.id, name, email, status)
            },
            onDismiss = {
                editingUser = null
                viewModel.clearDialogState()
            }
        )
    }

    deactivatingUser?.let { user ->
        ConfirmDeleteDialog(
            title = "Nonaktifkan akun?",
            message = "Akun \"${user.nama}\" tidak akan bisa masuk sampai diaktifkan kembali.",
            confirmLabel = "Nonaktifkan",
            onConfirm = {
                viewModel.quickUpdateStatus(user.id, "NONAKTIF")
                deactivatingUser = null
            },
            onDismiss = { deactivatingUser = null }
        )
    }

    deletingUser?.let { user ->
        ConfirmDeleteDialog(
            title = "Hapus akun?",
            message = "Akun \"${user.nama}\" (${user.email}) akan dihapus permanen.",
            onConfirm = {
                viewModel.deleteUser(user.id)
                deletingUser = null
            },
            onDismiss = { deletingUser = null }
        )
    }
}

@Composable
private fun UserAccountCard(
    user: UserDto,
    onActivate: () -> Unit,
    onDeactivate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    PrototypeCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                InitialsAvatar(name = user.nama)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = user.status)
            }

            if (user.role == "MEMPELAI") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isActive = user.status == "AKTIF"
                    Surface(
                        onClick = if (isActive) onDeactivate else onActivate,
                        color = if (isActive) SoftRoseBg else PastelMint,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isActive) "Nonaktifkan" else "Aktifkan",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) CrimsonError else MintText
                            )
                        }
                    }

                    PrototypeCircleIconButton(
                        iconRes = R.drawable.ic_pencil_5838eb,
                        contentDescription = "Ubah akun",
                        tint = VioletPrimary,
                        onClick = onEdit,
                        modifier = Modifier.size(40.dp)
                    )
                    PrototypeCircleIconButton(
                        iconRes = R.drawable.ic_trash2_b92d4b,
                        contentDescription = "Hapus akun",
                        tint = CrimsonError,
                        onClick = onDelete,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}
