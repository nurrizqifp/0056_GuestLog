package com.rizqi.guestlog.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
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
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.GuestSubmitViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GuestSubmitScreen(
    eventId: Int,
    eventTitle: String,
    onNavigateBack: () -> Unit,
    onGoToCheckCode: (code: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GuestSubmitViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSelectedPdf by remember { mutableStateOf(false) }

    LaunchedEffect(eventId, eventTitle) {
        viewModel.initEvent(eventId, eventTitle)
    }

    LaunchedEffect(state.proofUri) {
        val uri = state.proofUri
        if (uri == null) {
            previewBitmap = null
            isSelectedPdf = false
            return@LaunchedEffect
        }
        val mime = context.contentResolver.getType(uri).orEmpty()
        isSelectedPdf = mime.contains("pdf", ignoreCase = true)
        previewBitmap = if (isSelectedPdf) null else {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            }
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
        }.getOrNull() ?: uri.lastPathSegment.orEmpty().ifBlank { "Berkas terpilih" }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) viewModel.onProofSelected(uri, getFileName(uri)) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.onProofSelected(uri, getFileName(uri)) }

    val submitted = state.submittedResult
    if (submitted != null) {
        Scaffold(
            containerColor = BgLavenderWhite,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = modifier
        ) { innerPadding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.weight(0.6f))
                Image(
                    painter = painterResource(R.drawable.ill_wedding_invitation),
                    contentDescription = null,
                    modifier = Modifier.width(190.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Kehadiran terkirim!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Menunggu verifikasi panitia",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Purple ticket card with dashed line & yellow code
                Surface(
                    color = VioletPrimary,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            clipboard.setText(AnnotatedString(submitted.kodeKonfirmasi))
                            scope.launch {
                                snackbarHostState.showSnackbar("Kode konfirmasi disalin.")
                            }
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Text(
                            text = "KODE KONFIRMASI",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = submitted.kodeKonfirmasi,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 36.sp,
                                letterSpacing = 4.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = PastelYellow
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                        ) {
                            drawCircle(
                                color = BgLavenderWhite,
                                radius = 10.dp.toPx(),
                                center = Offset(0f, size.height / 2f)
                            )
                            drawCircle(
                                color = BgLavenderWhite,
                                radius = 10.dp.toPx(),
                                center = Offset(size.width, size.height / 2f)
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.55f),
                                start = Offset(18.dp.toPx(), size.height / 2f),
                                end = Offset(size.width - 18.dp.toPx(), size.height / 2f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Ketuk kode untuk menyalin · Simpan sekarang",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrototypeInfoBanner(
                    text = "Kode hanya muncul sekali. Ambil tangkapan layar untuk menyimpannya.",
                    iconRes = R.drawable.ic_smartphone_5838eb
                )

                Spacer(modifier = Modifier.weight(1f))

                PrototypePrimaryButton(
                    text = "Sudah disimpan",
                    trailingIconRes = R.drawable.ic_check_ffffff,
                    onClick = { onGoToCheckCode(submitted.kodeKonfirmasi) }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
        return
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogTopAppBar(
                title = "Konfirmasi kehadiran",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Lavender selected event header card
                Surface(
                    color = LavenderSoft,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ill_wedding_rings),
                            contentDescription = null,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Pernikahan",
                                style = MaterialTheme.typography.bodySmall,
                                color = VioletPrimary
                            )
                            Text(
                                text = eventTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nama lengkap",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    OutlinedTextField(
                        value = state.namaTamu,
                        onValueChange = viewModel::onNameChange,
                        placeholder = { Text("Masukkan nama lengkap (3–60 karakter)") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_user_round_5838eb),
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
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
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Kehadiran",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AttendanceChoiceChip(
                            label = "Hadir",
                            selected = state.statusHadir == "HADIR",
                            iconRes = if (state.statusHadir == "HADIR") R.drawable.ic_check_5838eb else R.drawable.ic_check_6c687f,
                            onClick = { viewModel.onStatusHadirChange("HADIR") },
                            modifier = Modifier.weight(1f)
                        )
                        AttendanceChoiceChip(
                            label = "Tidak hadir",
                            selected = state.statusHadir == "TIDAK_HADIR",
                            iconRes = if (state.statusHadir == "TIDAK_HADIR") R.drawable.ic_x_5838eb else R.drawable.ic_x_6c687f,
                            onClick = { viewModel.onStatusHadirChange("TIDAK_HADIR") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                GuestCountStepper(
                    count = state.jumlahOrang.toIntOrNull() ?: 1,
                    onCountChange = { viewModel.onJumlahOrangChange(it.toString()) },
                    errorText = state.fieldErrors["jumlahOrang"]
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Bukti undangan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )

                    PrototypeCard(
                        borderColor = if (state.fieldErrors["bukti"] != null) CrimsonError else BorderSoft
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (previewBitmap != null) {
                                Image(
                                    bitmap = previewBitmap!!.asImageBitmap(),
                                    contentDescription = "Pratinjau foto bukti",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PrototypePastelIconTile(
                                    iconRes = if (isSelectedPdf) R.drawable.ic_file_text_b92d4b else R.drawable.ic_cloud_upload_5838eb,
                                    containerColor = if (isSelectedPdf) SoftRoseBg else LavenderSoft,
                                    iconTint = if (isSelectedPdf) CrimsonError else VioletPrimary,
                                    size = 50.dp,
                                    iconSize = 24.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.proofLabel.isNotBlank()) state.proofLabel else "Pilih berkas",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "JPG, PNG, PDF · Maks. 2 MB",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    color = LavenderSoft,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_file_image_5838eb),
                                            contentDescription = null,
                                            tint = VioletPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Foto",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VioletPrimary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                    color = LavenderSoft,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_file_text_5838eb),
                                            contentDescription = null,
                                            tint = VioletPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PDF",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VioletPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    state.fieldErrors["bukti"]?.let { err ->
                        Text(text = err, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                    }
                }

                if (state.errorMessage != null) {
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
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))
            PrototypePrimaryButton(
                text = "Kirim kehadiran",
                trailingIconRes = R.drawable.ic_send_ffffff,
                isLoading = state.isSubmitting,
                onClick = viewModel::submit
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AttendanceChoiceChip(
    label: String,
    selected: Boolean,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) LavenderSoft else SurfaceWhite,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) VioletPrimary else BorderSoft),
        modifier = modifier.height(52.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (selected) VioletPrimary else InkMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) VioletPrimary else InkMuted
            )
        }
    }
}
