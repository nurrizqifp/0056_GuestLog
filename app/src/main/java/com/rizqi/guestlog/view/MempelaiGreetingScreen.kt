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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.rizqi.guestlog.modeldata.MempelaiGreetingDto
import com.rizqi.guestlog.repositori.GuestLogApplication
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelPinkSoft
import com.rizqi.guestlog.ui.theme.PastelYellowSoft
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.MempelaiGreetingViewModel
import kotlinx.coroutines.launch

@Composable
fun MempelaiGreetingScreen(
    eventId: Int?,
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MempelaiGreetingViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var eventMenuExpanded by remember { mutableStateOf(false) }
    var deletingGreeting by remember { mutableStateOf<MempelaiGreetingDto?>(null) }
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
                text = "Ucapan tamu",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary
            )

            if (state.events.size > 1 && state.selectedEvent != null) {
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
                                text = state.selectedEvent!!.namaMempelai,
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

            PrototypeSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari nama tamu"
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
                    message = "Belum ada acara yang terhubung dengan akun kamu.",
                    iconRes = R.drawable.ic_message_circle_heart_5838eb,
                    modifier = Modifier.weight(1f)
                )
                state.greetings.isEmpty() -> EmptyStateView(
                    title = "Belum ada ucapan",
                    message = "Ucapan dan doa dari tamu akan tampil di sini.",
                    iconRes = R.drawable.ic_message_circle_heart_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 2.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(state.greetings, key = { _, g -> g.id }) { index, item ->
                        val cardBg = if (index % 2 == 0) PastelPinkSoft else PastelYellowSoft
                        PrototypeCard(
                            containerColor = cardBg,
                            borderColor = null,
                            cornerRadius = 28.dp
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        color = Color.White,
                                        shape = CircleShape,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Image(
                                                painter = painterResource(R.drawable.ic_heart),
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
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
                                        if (!item.updatedAt.isNullOrBlank()) {
                                            Text(
                                                text = formatIsoTimestamp(item.updatedAt),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkMuted
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { deletingGreeting = item },
                                        color = Color.White,
                                        shape = CircleShape,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_trash2_b92d4b),
                                                contentDescription = "Hapus ucapan",
                                                tint = CrimsonError,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = item.ucapan,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    deletingGreeting?.let { greeting ->
        ConfirmDeleteDialog(
            title = "Hapus ucapan?",
            message = "Ucapan dari \"${greeting.namaTamu}\" akan dihapus permanen.",
            onConfirm = {
                viewModel.deleteGreeting(greeting.id)
                deletingGreeting = null
            },
            onDismiss = { deletingGreeting = null }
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
