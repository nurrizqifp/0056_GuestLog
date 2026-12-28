package com.rizqi.guestlog.view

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.VerificationViewModel
import kotlinx.coroutines.launch

@Composable
fun VerificationListScreen(
    eventId: Int?,
    onOpenDetail: (attendanceId: Int) -> Unit,
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerificationViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var eventMenuExpanded by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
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
            snackbarHostState.showSnackbar(msg)
            viewModel.clearListFeedback()
        }
    }

    LaunchedEffect(state.manualDialogSuccess) {
        if (state.manualDialogSuccess) {
            showManualDialog = false
            viewModel.clearManualDialog()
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
                    text = "Verifikasi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                PrototypeAddSquareButton(
                    onClick = {
                        viewModel.clearManualDialog()
                        showManualDialog = true
                    },
                    contentDescription = "Input manual"
                )
            }

            // Event selector dropdown pill
            if (state.events.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = { eventMenuExpanded = true },
                        color = LavenderSoft,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar_heart_5838eb),
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = state.selectedEvent?.namaMempelai ?: "Pilih acara",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = VioletPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_down_5838eb),
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = eventMenuExpanded,
                        onDismissRequest = { eventMenuExpanded = false },
                        containerColor = SurfaceWhite
                    ) {
                        state.events.forEach { ev ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${ev.namaMempelai} (${formatStatusLabel(ev.status)})",
                                        color = InkPrimary
                                    )
                                },
                                onClick = {
                                    eventMenuExpanded = false
                                    viewModel.selectEvent(ev)
                                }
                            )
                        }
                    }
                }
            }

            PrototypeSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari nama tamu"
            )

            PrototypeSegmentedTab(
                options = listOf(
                    "MENUNGGU" to "Menunggu",
                    "TERVERIFIKASI" to "Terverifikasi",
                    "DITOLAK" to "Ditolak"
                ),
                selected = state.selectedStatus ?: "MENUNGGU",
                onSelect = viewModel::onStatusFilterChange
            )

            when {
                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                state.errorMessage != null -> ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = { viewModel.initWithOptionalEvent(eventId) },
                    modifier = Modifier.weight(1f)
                )
                state.selectedEvent == null -> EmptyStateView(
                    title = "Belum ada acara",
                    message = "Buat acara terlebih dahulu untuk mulai memverifikasi tamu.",
                    iconRes = R.drawable.ic_calendar_days_5838eb,
                    modifier = Modifier.weight(1f)
                )
                state.attendances.isEmpty() -> EmptyStateView(
                    title = "Antrean kosong",
                    message = "Belum ada pengajuan tamu pada status ini.",
                    iconRes = R.drawable.ic_clipboard_check_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.attendances, key = { it.id }) { item ->
                        PrototypeCard(onClick = { onOpenDetail(item.id) }) {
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
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(status = item.statusVerifikasi)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog && state.selectedEvent != null) {
        ManualAttendanceDialog(
            isSubmitting = state.isSubmittingManual,
            dialogError = state.manualDialogError,
            fieldErrors = state.manualFieldErrors,
            onSave = { name, statusHadir, count, note ->
                viewModel.submitManualAttendance(name, statusHadir, count.toString(), note)
            },
            onDismiss = {
                showManualDialog = false
                viewModel.clearManualDialog()
            }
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
private fun ManualAttendanceDialog(
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onSave: (String, String, Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var statusHadir by remember { mutableStateOf("HADIR") }
    var jumlahOrang by remember { mutableIntStateOf(1) }
    var alasan by remember { mutableStateOf("") }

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
            Text(text = "Input kehadiran manual", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama tamu") },
                    singleLine = true,
                    isError = fieldErrors["namaTamu"] != null,
                    supportingText = fieldErrors["namaTamu"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                PrototypeSegmentedTab(
                    options = listOf(
                        "HADIR" to "Hadir",
                        "TIDAK_HADIR" to "Tidak hadir"
                    ),
                    selected = statusHadir,
                    onSelect = { if (it != null) statusHadir = it }
                )

                GuestCountStepper(
                    count = jumlahOrang,
                    onCountChange = { jumlahOrang = it },
                    errorText = fieldErrors["jumlahOrang"]
                )

                OutlinedTextField(
                    value = alasan,
                    onValueChange = { alasan = it },
                    label = { Text("Catatan / alasan manual") },
                    maxLines = 2,
                    isError = fieldErrors["alasan"] != null,
                    supportingText = fieldErrors["alasan"]?.let { { Text(it) } },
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
                onClick = { onSave(nama, statusHadir, jumlahOrang, alasan) },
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
