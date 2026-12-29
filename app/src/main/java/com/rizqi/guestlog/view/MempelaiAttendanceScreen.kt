package com.rizqi.guestlog.view

import androidx.compose.foundation.Image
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CoupleSerifItalicStyle
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.MempelaiAttendanceViewModel
import kotlinx.coroutines.launch

@Composable
fun MempelaiAttendanceScreen(
    eventId: Int?,
    onOpenLocalFiles: () -> Unit,
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MempelaiAttendanceViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var eventMenuExpanded by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, eventId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.initWithOptionalEvent(eventId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            val isSaved = msg.startsWith("Berhasil")
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = if (isSaved) "Lihat Berkas" else null,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onOpenLocalFiles()
            }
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Daftar kehadiran",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary
            )

            // Lavender couple banner (with switcher when >1 event)
            if (state.selectedEvent != null) {
                val hasMultiple = state.events.size > 1
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = { if (hasMultiple) eventMenuExpanded = true },
                        enabled = hasMultiple,
                        color = LavenderSoft,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ill_wedding_rings),
                                contentDescription = null,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.selectedEvent!!.namaMempelai,
                                    style = CoupleSerifItalicStyle.copy(
                                        fontSize = 22.sp,
                                        lineHeight = 26.sp
                                    ),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.attendances.size} tamu terdaftar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            if (hasMultiple) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_chevron_down_5838eb),
                                    contentDescription = "Pilih acara",
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = eventMenuExpanded,
                        onDismissRequest = { eventMenuExpanded = false },
                        containerColor = SurfaceWhite
                    ) {
                        state.events.forEach { ev ->
                            DropdownMenuItem(
                                text = { Text(ev.namaMempelai, color = InkPrimary) },
                                onClick = {
                                    eventMenuExpanded = false
                                    viewModel.selectEvent(ev)
                                }
                            )
                        }
                    }
                }
            }

            when {
                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                state.errorMessage != null -> ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = { viewModel.initWithOptionalEvent(eventId) },
                    modifier = Modifier.weight(1f)
                )
                state.selectedEvent == null -> EmptyStateView(
                    title = "Belum ada acara",
                    message = "Belum ada acara yang terhubung dengan akun kamu.",
                    iconRes = R.drawable.ic_calendar_heart_5838eb,
                    modifier = Modifier.weight(1f)
                )
                state.attendances.isEmpty() -> EmptyStateView(
                    title = "Belum ada tamu",
                    message = "Daftar konfirmasi kehadiran akan tampil di sini.",
                    iconRes = R.drawable.ic_users_round_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.attendances) { item ->
                        PrototypeCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                InitialsAvatar(name = item.namaTamu)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.namaTamu,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatStatusLabel(item.statusHadir)} · ${item.jumlahOrang} orang",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                    Text(
                                        text = if (!item.verifiedAt.isNullOrBlank()) {
                                            formatIsoTimestamp(item.verifiedAt)
                                        } else {
                                            "Belum diverifikasi"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(status = item.statusVerifikasi)
                            }
                        }
                    }
                }
            }

            if (state.selectedEvent != null) {
                PrototypePrimaryButton(
                    text = "Unduh CSV",
                    trailingIconRes = R.drawable.ic_download_ffffff,
                    isLoading = state.isExporting,
                    enabled = state.attendances.isNotEmpty() && !state.isExporting,
                    onClick = viewModel::exportCsv
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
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
