package com.rizqi.guestlog.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.viewmodel.GuestCodeViewModel
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider

@Composable
fun GuestCheckCodeScreen(
    initialCode: String? = null,
    onNavigateBack: () -> Unit,
    onOpenGreeting: (code: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GuestCodeViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showCancelConfirm by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(initialCode) {
        if (!initialCode.isNullOrBlank()) {
            viewModel.checkCode(initialCode)
        }
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            if (msg.startsWith("Pengajuan diperbarui")) {
                isEditing = false
            }
            viewModel.clearFeedback()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) viewModel.onEditProofSelected(uri, resolveUriFileName(context, uri, fallback = "Berkas baru")) }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.onEditProofSelected(uri, resolveUriFileName(context, uri, fallback = "Berkas baru")) }

    if (showCancelConfirm) {
        ConfirmDeleteDialog(
            title = "Batalkan pengajuan?",
            message = "Pengajuan kehadiran dan berkas bukti akan dihapus permanen.",
            confirmLabel = "Batalkan pengajuan",
            onConfirm = {
                showCancelConfirm = false
                isEditing = false
                viewModel.cancelAttendance()
            },
            onDismiss = { showCancelConfirm = false }
        )
    }

    val att = state.attendance

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogTopAppBar(
                title = when {
                    att == null -> "Cek status"
                    isEditing -> "Ubah pengajuan"
                    else -> "Status kehadiran"
                },
                canNavigateBack = true,
                onNavigateUp = {
                    if (isEditing) isEditing = false else onNavigateBack()
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        when {
            att == null -> GuestCodeInputSection(
                state = state,
                onCodeChange = viewModel::onCodeInputChange,
                onCheckClick = { viewModel.checkCode() },
                modifier = Modifier.padding(innerPadding)
            )
            isEditing -> GuestAttendanceEditSection(
                state = state,
                onEditNameChange = viewModel::onEditNameChange,
                onEditStatusHadirChange = viewModel::onEditStatusHadirChange,
                onEditJumlahOrangChange = viewModel::onEditJumlahOrangChange,
                onPickPhoto = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onPickPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
                onSave = viewModel::updateAttendance,
                modifier = Modifier.padding(innerPadding)
            )
            else -> GuestAttendanceStatusSection(
                att = att,
                isUpdating = state.isUpdating,
                onOpenGreeting = { onOpenGreeting(state.activeCode) },
                onEditClick = { isEditing = true },
                onCancelClick = { showCancelConfirm = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
