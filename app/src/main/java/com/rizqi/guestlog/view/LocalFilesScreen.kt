package com.rizqi.guestlog.view

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.modeldata.DownloadedCsvFile
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.MintText
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.LocalFilesViewModel
import kotlinx.coroutines.launch

@Composable
fun LocalFilesScreen(
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LocalFilesViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var deletingFile by remember { mutableStateOf<DownloadedCsvFile?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadFiles()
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Berkas tersimpan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                Text(
                    text = "Folder Download",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
            }

            when {
                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                state.files.isEmpty() -> EmptyStateView(
                    title = "Belum ada berkas",
                    message = "Berkas CSV kehadiran yang kamu unduh akan tampil di sini.",
                    iconRes = R.drawable.ic_folder_down_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.files, key = { it.uriString }) { file ->
                        PrototypeCard(
                            onClick = {
                                val uri = viewModel.getViewableUri(file)
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "text/csv")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching { context.startActivity(intent) }
                                    .onFailure {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Tidak ada aplikasi untuk membuka berkas CSV.")
                                        }
                                    }
                            }
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    PrototypePastelIconTile(
                                        iconRes = R.drawable.ic_file_spreadsheet_165c4a,
                                        containerColor = PastelMint,
                                        iconTint = MintText,
                                        size = 52.dp,
                                        iconSize = 24.dp,
                                        cornerRadius = 16.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = file.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatEpochMillis(file.dateModifiedMillis)} · ${formatFileSize(file.sizeBytes)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }

                                PrototypeDangerButton(
                                    text = "Hapus berkas",
                                    trailingIconRes = R.drawable.ic_trash2_b92d4b,
                                    onClick = { deletingFile = file }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    deletingFile?.let { file ->
        ConfirmDeleteDialog(
            title = "Hapus berkas CSV?",
            message = "Berkas \"${file.displayName}\" akan dihapus dari folder Download.",
            onConfirm = {
                viewModel.deleteFile(file)
                deletingFile = null
            },
            onDismiss = { deletingFile = null }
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
