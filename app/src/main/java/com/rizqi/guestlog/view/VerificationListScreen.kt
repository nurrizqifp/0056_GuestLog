package com.rizqi.guestlog.view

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
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.VerificationViewModel

@Composable
fun VerificationListScreen(
    eventId: Int?,
    onOpenDetail: (attendanceId: Int) -> Unit,
    onHelpClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VerificationViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    var showManualDialog by remember { mutableStateOf(false) }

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
                    text = "Verifikasi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                if (state.selectedEvent?.status == "AKTIF") {
                    PrototypeAddSquareButton(
                        onClick = {
                            viewModel.clearManualDialog()
                            showManualDialog = true
                        },
                        contentDescription = "Input manual"
                    )
                }
            }

            if (state.events.isNotEmpty()) {
                EventSelectorDropdown(
                    events = state.events,
                    selectedEvent = state.selectedEvent,
                    onSelect = viewModel::selectEvent,
                    itemLabel = { ev -> "${ev.namaMempelai} (${formatStatusLabel(ev.status)})" }
                )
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
            onClearFieldError = viewModel::clearManualFieldError,
            onSave = { name, statusHadir, count, note ->
                viewModel.submitManualAttendance(name, statusHadir, count.toString(), note)
            },
            onDismiss = {
                showManualDialog = false
                viewModel.clearManualDialog()
            }
        )
    }
}
