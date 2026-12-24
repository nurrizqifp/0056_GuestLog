package com.rizqi.guestlog.view

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.MintText
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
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

    fun getFileName(uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull() ?: uri.lastPathSegment.orEmpty().ifBlank { "Berkas baru" }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) viewModel.onEditProofSelected(uri, getFileName(uri)) }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.onEditProofSelected(uri, getFileName(uri)) }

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
        if (att == null) {
            // 8-box OTP-style confirmation code entry screen (023_tamu_cek_kode)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.weight(0.6f))
                PrototypeSparkleBadge(
                    iconRes = R.drawable.ic_key_round,
                    containerColor = PastelYellow,
                    iconTint = InkPrimary
                )
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Kode konfirmasi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ketuk kolom untuk memasukkan kode.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))

                BasicTextField(
                    value = state.codeInput,
                    onValueChange = viewModel::onCodeInputChange,
                    singleLine = true,
                    cursorBrush = SolidColor(VioletPrimary),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    decorationBox = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (i in 0 until 8) {
                                val char = state.codeInput.getOrNull(i)
                                val isCurrent = i == state.codeInput.length
                                Surface(
                                    color = SurfaceWhite,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (isCurrent) 1.8.dp else 1.dp,
                                        color = if (isCurrent) VioletPrimary else BorderSoft
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = char?.toString() ?: "·",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = if (char != null) 20.sp else 24.sp
                                            ),
                                            color = if (char != null) InkPrimary else InkMuted
                                        )
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                state.fieldErrors["kode"]?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                }

                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = SoftRoseBg,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.errorMessage.orEmpty(),
                            color = CrimsonError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                PrototypeInfoBanner(
                    text = "Gunakan kode yang kamu simpan saat mengirim kehadiran.",
                    iconRes = R.drawable.ic_ticket_check_5838eb
                )

                Spacer(modifier = Modifier.weight(1f))

                PrototypePrimaryButton(
                    text = "Cek status",
                    trailingIconRes = R.drawable.ic_arrow_right_ffffff,
                    isLoading = state.isLoading,
                    onClick = { viewModel.checkCode() }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        } else if (isEditing) {
            // Inline edit form (027_tamu_ubah_pengajuan)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    PrototypeInfoBanner(
                        text = "Setelah disimpan, status pengajuan akan kembali menjadi Menunggu.",
                        iconRes = R.drawable.ic_info_5838eb
                    )
                    Text("Nama lengkap", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = state.editName,
                        onValueChange = viewModel::onEditNameChange,
                        singleLine = true,
                        isError = state.fieldErrors["namaTamu"] != null,
                        supportingText = state.fieldErrors["namaTamu"]?.let { { Text(it) } },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceWhite,
                            unfocusedContainerColor = SurfaceWhite,
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = BorderSoft
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Kehadiran", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("HADIR" to "Hadir", "TIDAK_HADIR" to "Tidak hadir").forEach { (code, label) ->
                            val selected = state.editStatusHadir == code
                            Surface(
                                onClick = { viewModel.onEditStatusHadirChange(code) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) LavenderSoft else SurfaceWhite,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) VioletPrimary else BorderSoft
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) VioletPrimary else InkMuted
                                    )
                                }
                            }
                        }
                    }
                    GuestCountStepper(
                        count = state.editJumlahOrang.toIntOrNull() ?: 1,
                        onCountChange = { viewModel.onEditJumlahOrangChange(it.toString()) },
                        errorText = state.fieldErrors["jumlahOrang"]
                    )
                    Text("Ganti bukti (opsional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        PrototypeTonalButton(
                            text = "Foto",
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        PrototypeTonalButton(
                            text = "PDF",
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (state.editProofLabel.isNotBlank()) {
                        Text(
                            text = "Bukti baru: ${state.editProofLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VioletPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                PrototypePrimaryButton(
                    text = "Simpan ulang",
                    trailingIconRes = R.drawable.ic_check_ffffff,
                    isLoading = state.isUpdating,
                    onClick = viewModel::updateAttendance
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        } else {
            // Status display (024_menunggu / 025_ditolak / 026_terverifikasi)
            val (badgeIcon, badgeColor, badgeTint, title, infoText) = when (att.statusVerifikasi) {
                "TERVERIFIKASI" -> StatusScreenMeta(
                    R.drawable.ic_badge_check_165c4a,
                    PastelMint,
                    MintText,
                    "Terverifikasi",
                    "Sekarang kamu bisa mengirim ucapan untuk mempelai."
                )
                "DITOLAK" -> StatusScreenMeta(
                    R.drawable.ic_shield_x_b92d4b,
                    SoftRoseBg,
                    CrimsonError,
                    "Ditolak",
                    "Periksa data dan unggah bukti yang benar untuk mengajukan ulang."
                )
                else -> StatusScreenMeta(
                    R.drawable.ic_hourglass,
                    PastelYellow,
                    InkPrimary,
                    "Menunggu",
                    "Panitia sedang memeriksa bukti undanganmu."
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.weight(0.5f))
                PrototypeSparkleBadge(
                    iconRes = badgeIcon,
                    containerColor = badgeColor,
                    iconTint = badgeTint
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(22.dp))

                PrototypeCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        StatusInfoRow(R.drawable.ic_user_round_5838eb, "Nama", att.nama)
                        StatusInfoRow(R.drawable.ic_users_round_5838eb, "Jumlah orang", "${att.jumlahOrang}")
                        StatusInfoRow(R.drawable.ic_ticket_check_5838eb, "Kehadiran", formatStatusLabel(att.statusHadir))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                PrototypeInfoBanner(text = infoText)

                Spacer(modifier = Modifier.weight(1f))

                if (att.statusVerifikasi == "TERVERIFIKASI") {
                    PrototypePrimaryButton(
                        text = "Buka ucapan",
                        trailingIconRes = R.drawable.ic_message_circle_heart_ffffff,
                        onClick = { onOpenGreeting(state.activeCode) }
                    )
                } else {
                    PrototypePrimaryButton(
                        text = if (att.statusVerifikasi == "DITOLAK") "Ajukan ulang" else "Ubah kehadiran",
                        trailingIconRes = R.drawable.ic_pencil_ffffff,
                        onClick = { isEditing = true }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PrototypeDangerButton(
                        text = "Batalkan pengajuan",
                        trailingIconRes = R.drawable.ic_trash2_b92d4b,
                        enabled = !state.isUpdating,
                        onClick = { showCancelConfirm = true }
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

private data class StatusScreenMeta(
    val iconRes: Int,
    val bgColor: androidx.compose.ui.graphics.Color,
    val iconTint: androidx.compose.ui.graphics.Color,
    val title: String,
    val infoText: String
)

@Composable
private fun StatusInfoRow(iconRes: Int, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = VioletPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = InkMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary
        )
    }
}
