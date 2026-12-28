package com.rizqi.guestlog.view

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.PastelYellowSoft
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.VerificationViewModel

@Composable
fun VerificationDetailScreen(
    attendanceId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerificationViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showRejectDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showZoomDialog by remember { mutableStateOf(false) }

    LaunchedEffect(attendanceId) {
        viewModel.loadDetail(attendanceId)
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearDetailFeedback()
        }
    }

    LaunchedEffect(state.deletedSuccess) {
        if (state.deletedSuccess) {
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GuestLogTopAppBar(
                title = "Detail verifikasi",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (state.attendance != null) {
                        PrototypeCircleIconButton(
                            iconRes = R.drawable.ic_trash2_b92d4b,
                            contentDescription = "Hapus kehadiran",
                            tint = CrimsonError,
                            onClick = { showDeleteDialog = true }
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        when {
            state.isLoading -> LoadingView(modifier = Modifier.padding(innerPadding))
            state.errorMessage != null -> ErrorRetryView(
                message = state.errorMessage.orEmpty(),
                onRetry = { viewModel.loadDetail(attendanceId) },
                onSecondaryAction = onNavigateBack,
                modifier = Modifier.padding(innerPadding)
            )
            state.attendance != null -> {
                val item = state.attendance!!
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp, bottom = 24.dp)
                ) {
                    // Guest summary card
                    PrototypeCard {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                InitialsAvatar(name = item.namaTamu, size = 54.dp)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.namaTamu,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${formatStatusLabel(item.statusHadir)} · ${item.jumlahOrang} orang",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(status = item.statusVerifikasi)
                            }

                            if (!item.alasan.isNullOrBlank()) {
                                Surface(
                                    color = if (item.statusVerifikasi == "DITOLAK") SoftRoseBg else PastelYellowSoft,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Catatan: ${item.alasan}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (item.statusVerifikasi == "DITOLAK") CrimsonError else InkPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (!item.verifiedAt.isNullOrBlank()) {
                                Text(
                                    text = "Diverifikasi: ${formatIsoTimestamp(item.verifiedAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        }
                    }

                    // Proof preview section
                    Text(
                        text = "Bukti undangan",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )

                    Surface(
                        color = PastelYellowSoft,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, BorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 220.dp)
                                .padding(14.dp)
                        ) {
                            when {
                                !item.hasBukti -> Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_file_text_5838eb),
                                        contentDescription = null,
                                        tint = VioletPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Tidak ada berkas bukti (input manual).",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                                state.isLoadingProof -> CircularProgressIndicator(color = VioletPrimary)
                                state.proofError != null -> Text(
                                    text = state.proofError.orEmpty(),
                                    color = CrimsonError,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                state.proofBitmap != null -> Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        bitmap = state.proofBitmap!!.asImageBitmap(),
                                        contentDescription = "Bukti undangan",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 360.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(SurfaceWhite)
                                            .clickable { showZoomDialog = true }
                                    )
                                    Text(
                                        text = if (state.isProofPdf) {
                                            "Pratinjau halaman 1 PDF · ketuk untuk perbesar"
                                        } else {
                                            "Ketuk gambar untuk memperbesar"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }

                    if (state.isProofPdf && state.pdfShareUri != null) {
                        PrototypeTonalButton(
                            text = "Buka PDF eksternal",
                            trailingIconRes = R.drawable.ic_file_text_5838eb,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(state.pdfShareUri, "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PrototypeDangerButton(
                            text = "Tolak",
                            trailingIconRes = R.drawable.ic_x_b92d4b,
                            enabled = !state.isSubmittingAction,
                            onClick = { showRejectDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        PrototypePrimaryButton(
                            text = "Verifikasi",
                            trailingIconRes = R.drawable.ic_check_check_ffffff,
                            isLoading = state.isSubmittingAction,
                            enabled = !state.isSubmittingAction,
                            onClick = { viewModel.verify(attendanceId, "TERVERIFIKASI", null) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showZoomDialog && state.proofBitmap != null) {
        Dialog(
            onDismissRequest = { showZoomDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { showZoomDialog = false }
                    .padding(16.dp)
            ) {
                Image(
                    bitmap = state.proofBitmap!!.asImageBitmap(),
                    contentDescription = "Perbesar bukti",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (showRejectDialog) {
        RejectReasonDialog(
            errorText = state.rejectReasonError,
            onConfirm = { reason ->
                if (reason.trim().isNotEmpty()) {
                    showRejectDialog = false
                }
                viewModel.verify(attendanceId, "DITOLAK", reason)
            },
            onDismiss = {
                showRejectDialog = false
                viewModel.clearDetailFeedback()
            }
        )
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Hapus kehadiran?",
            message = "Data kehadiran tamu ini akan dihapus permanen.",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteAttendance(attendanceId)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun RejectReasonDialog(
    errorText: String?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = "Alasan penolakan", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                placeholder = { Text("Contoh: Foto undangan kurang jelas") },
                maxLines = 3,
                isError = !errorText.isNullOrBlank(),
                supportingText = errorText?.let { { Text(it) } },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BgLavenderWhite,
                    unfocusedContainerColor = BgLavenderWhite,
                    focusedBorderColor = CrimsonError,
                    unfocusedBorderColor = BorderSoft
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
            ) {
                Text(text = "Tolak pengajuan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Batal", color = InkMuted) }
        }
    )
}
