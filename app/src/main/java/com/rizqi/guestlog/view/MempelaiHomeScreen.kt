package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.MempelaiEventViewModel

@Composable
fun MempelaiHomeScreen(
    onOpenAttendances: (eventId: Int) -> Unit,
    onOpenGreetings: (eventId: Int) -> Unit,
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MempelaiEventViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadMyEvents()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogBrandTopBar(
                onHelpClick = onHelpClick,
                onLogoutClick = { showLogoutDialog = true }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        when {
            state.isLoading && state.events.isEmpty() -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            state.errorMessage != null && state.events.isEmpty() -> {
                ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = viewModel::loadMyEvents,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            state.events.isEmpty() -> {
                EmptyStateView(
                    title = "Belum ada acara terhubung",
                    message = "Hubungi panitia untuk menghubungkan akun kamu dengan acara pernikahan.",
                    iconRes = R.drawable.ic_calendar_heart_5838eb,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                val primary = state.events.firstOrNull { it.status == "AKTIF" } ?: state.events.first()

                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp, bottom = 24.dp)
                ) {
                    Text(
                        text = "Acara saya",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )

                    PrototypeHeroEventCard(
                        category = primary.namaKategori ?: "Acara",
                        coupleName = primary.namaMempelai,
                        dateText = formatDateIndonesian(primary.tanggal),
                        locationText = primary.lokasi,
                        onClick = { onOpenAttendances(primary.id) }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Ringkasan",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MempelaiSummaryTile(
                                count = state.pendingCount,
                                label = "Menunggu",
                                iconRes = R.drawable.ic_users_round,
                                containerColor = PastelMint,
                                onClick = { onOpenAttendances(primary.id) },
                                modifier = Modifier.weight(1f)
                            )
                            MempelaiSummaryTile(
                                count = state.greetingCount,
                                label = "Ucapan",
                                iconRes = R.drawable.ic_message_circle_heart,
                                containerColor = PastelPink,
                                onClick = { onOpenGreetings(primary.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    PrototypeCard(onClick = { onOpenAttendances(primary.id) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            PrototypePastelIconTile(
                                iconRes = R.drawable.ic_file_text_5838eb,
                                containerColor = LavenderSoft,
                                iconTint = VioletPrimary,
                                size = 50.dp,
                                iconSize = 24.dp,
                                cornerRadius = 16.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Daftar kehadiran",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Lihat & unduh CSV",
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
                }
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun MempelaiSummaryTile(
    count: Int,
    label: String,
    iconRes: Int,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.aspectRatio(1.08f)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = InkPrimary,
                modifier = Modifier.size(26.dp)
            )
            Column {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 36.sp,
                        lineHeight = 40.sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}
