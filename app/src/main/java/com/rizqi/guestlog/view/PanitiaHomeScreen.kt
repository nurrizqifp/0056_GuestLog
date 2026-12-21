package com.rizqi.guestlog.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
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
import com.rizqi.guestlog.ui.theme.LavenderMuted
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import com.rizqi.guestlog.viewmodel.PanitiaHomeViewModel

@Composable
fun PanitiaHomeScreen(
    onOpenVerification: (eventId: Int) -> Unit,
    onOpenEvents: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenEventDetail: (eventId: Int) -> Unit,
    onHelpClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PanitiaHomeViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadDashboard()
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
            state.isLoading && state.activeEvents.isEmpty() -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            state.errorMessage != null && state.activeEvents.isEmpty() -> {
                ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = viewModel::loadDashboard,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                val greetingName = state.staffName
                    .trim()
                    .substringBefore(' ')
                    .ifBlank { "Panitia" }
                val nextEvent = state.activeEvents.firstOrNull()

                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp, bottom = 24.dp)
                ) {
                    // Greeting header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Halo, $greetingName!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = PastelYellow,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Panitia",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Hero card: Menunggu verifikasi
                    Surface(
                        onClick = { onOpenVerification(nextEvent?.id ?: 0) },
                        color = VioletPrimary,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .align(Alignment.CenterStart)
                            ) {
                                Text(
                                    text = "Menunggu verifikasi",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LavenderMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${state.pendingCount}",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = 52.sp,
                                        lineHeight = 56.sp
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PastelYellow
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "pengajuan perlu dicek",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }

                            Image(
                                painter = painterResource(R.drawable.ic_clipboard_check_dcd4ff),
                                contentDescription = null,
                                alpha = 0.55f,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(72.dp)
                            )

                            Surface(
                                color = Color.White,
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_arrow_up_right),
                                        contentDescription = "Buka verifikasi",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Kelola section
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Kelola",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            PanitiaQuickTile(
                                label = "Acara",
                                iconRes = R.drawable.ic_calendar_plus,
                                tileColor = PastelYellow,
                                onClick = onOpenEvents,
                                modifier = Modifier.weight(1f)
                            )
                            PanitiaQuickTile(
                                label = "Kategori",
                                iconRes = R.drawable.ic_tags,
                                tileColor = PastelPink,
                                onClick = onOpenCategories,
                                modifier = Modifier.weight(1f)
                            )
                            PanitiaQuickTile(
                                label = "Akun",
                                iconRes = R.drawable.ic_user_round_plus,
                                tileColor = PastelMint,
                                onClick = onOpenUsers,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Acara terdekat section
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Acara terdekat",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary
                            )
                            Text(
                                text = "${state.activeEvents.size} aktif · ${state.archivedCount} arsip",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }

                        if (nextEvent != null) {
                            PrototypeCard(
                                onClick = { onOpenEventDetail(nextEvent.id) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    PrototypePastelIconTile(
                                        iconRes = R.drawable.ic_calendar_heart_5838eb,
                                        containerColor = LavenderSoft,
                                        iconTint = VioletPrimary,
                                        size = 54.dp,
                                        iconSize = 24.dp,
                                        cornerRadius = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nextEvent.namaMempelai,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatDateIndonesian(nextEvent.tanggal)} · ${nextEvent.lokasi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
                        } else {
                            PrototypeCard(onClick = onOpenEvents) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    PrototypePastelIconTile(
                                        iconRes = R.drawable.ic_calendar_days_5838eb,
                                        containerColor = LavenderSoft,
                                        iconTint = VioletPrimary,
                                        size = 50.dp,
                                        iconSize = 22.dp,
                                        cornerRadius = 16.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Belum ada acara aktif",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Ketuk untuk membuat acara baru.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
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
private fun PanitiaQuickTile(
    label: String,
    iconRes: Int,
    tileColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PrototypeCard(
        onClick = onClick,
        cornerRadius = 24.dp,
        modifier = modifier.aspectRatio(0.95f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            PrototypePastelIconTile(
                iconRes = iconRes,
                containerColor = tileColor,
                iconTint = InkPrimary,
                size = 48.dp,
                iconSize = 22.dp,
                cornerRadius = 16.dp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
