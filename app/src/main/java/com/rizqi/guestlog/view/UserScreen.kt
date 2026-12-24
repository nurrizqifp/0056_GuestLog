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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.MintText
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun UserScreen(
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UserViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var deactivatingUser by remember { mutableStateOf<UserDto?>(null) }
    var deletingUser by remember { mutableStateOf<UserDto?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (state.selectedStatus == null) {
            viewModel.onStatusFilterChange("MENUNGGU_AKTIVASI")
        }
    }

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
                    "MENUNGGU_AKTIVASI" to "Menunggu",
                    "AKTIF" to "Aktif",
                    "NONAKTIF" to "Nonaktif"
                ),
                selected = state.selectedStatus ?: "MENUNGGU_AKTIVASI",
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
                    message = "Belum ada akun mempelai pada status ini.",
                    iconRes = R.drawable.ic_users_round_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.users, key = { it.id }) { user ->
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

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (user.status != "AKTIF") {
                                        Surface(
                                            onClick = { viewModel.quickUpdateStatus(user.id, "AKTIF") },
                                            color = PastelMint,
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
                                                    text = "Aktifkan",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MintText
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            onClick = { deactivatingUser = user },
                                            color = SoftRoseBg,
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
                                                    text = "Nonaktifkan",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = CrimsonError
                                                )
                                            }
                                        }
                                    }

                                    PrototypeCircleIconButton(
                                        iconRes = R.drawable.ic_pencil_5838eb,
                                        contentDescription = "Ubah akun",
                                        tint = VioletPrimary,
                                        onClick = {
                                            viewModel.clearDialogState()
                                            editingUser = user
                                        },
                                        modifier = Modifier.size(40.dp)
                                    )
                                    PrototypeCircleIconButton(
                                        iconRes = R.drawable.ic_trash2_b92d4b,
                                        contentDescription = "Hapus akun",
                                        tint = CrimsonError,
                                        onClick = { deletingUser = user },
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                        }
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
private fun CreateUserDialog(
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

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
            Text(text = "Tambah akun mempelai", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama lengkap") },
                    singleLine = true,
                    isError = fieldErrors["nama"] != null,
                    supportingText = fieldErrors["nama"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    isError = fieldErrors["email"] != null,
                    supportingText = fieldErrors["email"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata sandi") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = fieldErrors["password"] != null,
                    supportingText = fieldErrors["password"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!dialogError.isNullOrBlank()) {
                    Text(text = dialogError, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, password) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) {
                Text(text = "Buat akun", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Batal", color = InkMuted) }
        }
    )
}

@Composable
private fun EditUserDialog(
    user: UserDto,
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(user) { mutableStateOf(user.nama) }
    var email by remember(user) { mutableStateOf(user.email) }
    var status by remember(user) { mutableStateOf(user.status) }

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
            Text(text = "Ubah akun mempelai", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama lengkap") },
                    singleLine = true,
                    isError = fieldErrors["nama"] != null,
                    supportingText = fieldErrors["nama"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    isError = fieldErrors["email"] != null,
                    supportingText = fieldErrors["email"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Status akun",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                )
                PrototypeSegmentedTab(
                    options = listOf(
                        "MENUNGGU_AKTIVASI" to "Menunggu",
                        "AKTIF" to "Aktif",
                        "NONAKTIF" to "Nonaktif"
                    ),
                    selected = status,
                    onSelect = { if (it != null) status = it }
                )
                if (!dialogError.isNullOrBlank()) {
                    Text(text = dialogError, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, status) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) {
                Text(text = "Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Batal", color = InkMuted) }
        }
    )
}
