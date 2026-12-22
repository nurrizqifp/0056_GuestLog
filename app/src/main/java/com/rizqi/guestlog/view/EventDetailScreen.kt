package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rizqi.guestlog.R
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.VioletPrimary
import kotlinx.coroutines.launch

@Composable
fun EventDetailScreen(
    eventId: Int,
    onNavigateBack: () -> Unit,
    onEditEvent: (eventId: Int) -> Unit,
    onOpenVerification: (eventId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as GuestLogApplication }
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var event by remember { mutableStateOf<EventDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    fun loadDetail() {
        scope.launch {
            isLoading = true
            errorMessage = null
            when (val res = app.container.eventRepository.getEventDetail(eventId)) {
                is ApiResult.Success -> {
                    event = res.data
                    isLoading = false
                }
                is ApiResult.Error -> {
                    errorMessage = res.message
                    isLoading = false
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, eventId) {
        val observer = LifecycleEventObserver { _, lifecycleEvent ->
            if (lifecycleEvent == Lifecycle.Event.ON_RESUME) {
                loadDetail()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GuestLogTopAppBar(
                title = "Detail acara",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        when {
            isLoading && event == null -> LoadingView(modifier = Modifier.padding(innerPadding))
            errorMessage != null && event == null -> ErrorRetryView(
                message = errorMessage.orEmpty(),
                onRetry = ::loadDetail,
                onSecondaryAction = onNavigateBack,
                modifier = Modifier.padding(innerPadding)
            )
            event != null -> {
                val item = event!!
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp, bottom = 24.dp)
                ) {
                    PrototypeHeroEventCard(
                        category = item.namaKategori ?: "Acara",
                        coupleName = item.namaMempelai,
                        dateText = formatDateIndonesian(item.tanggal),
                        locationText = item.lokasi,
                        onClick = { onOpenVerification(item.id) }
                    )

                    // Info card 1: Schedule & Location
                    PrototypeCard {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.namaAcara,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(status = item.status)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_calendar_days_5838eb),
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${formatDateIndonesian(item.tanggal)} · ${formatTimeShort(item.waktu)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_map_pin_5838eb),
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = buildString {
                                        append(item.lokasi)
                                        if (!item.alamat.isNullOrBlank()) {
                                            append(", ")
                                            append(item.alamat)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                            if (!item.deskripsi.isNullOrBlank()) {
                                Text(
                                    text = item.deskripsi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                            }
                        }
                    }

                    // Info card 2: Akun mempelai
                    PrototypeCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            PrototypePastelIconTile(
                                iconRes = R.drawable.ic_heart,
                                containerColor = PastelPink,
                                iconTint = InkPrimary,
                                size = 48.dp,
                                iconSize = 22.dp,
                                cornerRadius = 16.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Akun mempelai",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                Text(
                                    text = item.namaAkunMempelai ?: "Belum terhubung",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                            }
                        }
                    }

                    // Info card 3: Verifikasi tamu shortcut
                    PrototypeCard(onClick = { onOpenVerification(item.id) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            PrototypePastelIconTile(
                                iconRes = R.drawable.ic_clipboard_check,
                                containerColor = PastelMint,
                                iconTint = InkPrimary,
                                size = 48.dp,
                                iconSize = 22.dp,
                                cornerRadius = 16.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Verifikasi tamu",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Lihat antrean konfirmasi kehadiran",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_right_6c687f),
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    PrototypePrimaryButton(
                        text = "Ubah acara",
                        trailingIconRes = R.drawable.ic_pencil_ffffff,
                        onClick = { onEditEvent(item.id) }
                    )

                    if (item.status == "AKTIF") {
                        PrototypeTonalButton(
                            text = "Arsipkan / Hapus",
                            trailingIconRes = R.drawable.ic_archive_5838eb,
                            enabled = !isDeleting,
                            onClick = { showDeleteDialog = true }
                        )
                    } else {
                        PrototypeDangerButton(
                            text = "Hapus acara",
                            trailingIconRes = R.drawable.ic_trash2_b92d4b,
                            enabled = !isDeleting,
                            onClick = { showDeleteDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog && event != null) {
        val target = event!!
        ConfirmDeleteDialog(
            title = "Hapus atau arsipkan acara?",
            message = "Jika \"${target.namaAcara}\" sudah memiliki data kehadiran, acara akan diarsipkan secara otomatis.",
            confirmLabel = "Lanjutkan",
            onConfirm = {
                showDeleteDialog = false
                isDeleting = true
                scope.launch {
                    when (val res = app.container.eventRepository.deleteOrArchiveEvent(target.id)) {
                        is ApiResult.Success -> {
                            isDeleting = false
                            if (res.data.action == "ARCHIVED") {
                                snackbarHostState.showSnackbar("Acara memiliki data kehadiran sehingga diarsipkan.")
                                loadDetail()
                            } else {
                                onNavigateBack()
                            }
                        }
                        is ApiResult.Error -> {
                            isDeleting = false
                            snackbarHostState.showSnackbar(res.message)
                        }
                    }
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}
