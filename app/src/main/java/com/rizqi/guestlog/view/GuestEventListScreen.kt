package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.viewmodel.GuestEventViewModel
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider

@Composable
fun GuestEventListScreen(
    onNavigateBack: () -> Unit,
    onHelpClick: () -> Unit,
    onSelectEvent: (eventId: Int, eventTitle: String) -> Unit,
    onCheckCodeClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GuestEventViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogTopAppBar(
                title = "Tamu",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    PrototypeCircleIconButton(
                        iconRes = R.drawable.ic_circle_help,
                        contentDescription = "Panduan",
                        onClick = onHelpClick
                    )
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            when {
                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                state.errorMessage != null -> ErrorRetryView(
                    message = state.errorMessage.orEmpty(),
                    onRetry = viewModel::loadPublicEvents,
                    modifier = Modifier.weight(1f)
                )
                state.events.isEmpty() -> EmptyStateView(
                    title = "Belum ada acara aktif",
                    message = "Saat ini belum ada acara pernikahan aktif yang tersedia.",
                    iconRes = R.drawable.ic_calendar_days_5838eb,
                    modifier = Modifier.weight(1f)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Text(
                            text = "Pilih acara",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary
                        )
                    }
                    itemsIndexed(state.events, key = { _, e -> e.id }) { index, event ->
                        if (index == 0) {
                            PrototypeHeroEventCard(
                                category = event.kategori,
                                coupleName = event.namaMempelai,
                                dateText = formatDateIndonesian(event.tanggal),
                                locationText = event.lokasi,
                                onClick = { onSelectEvent(event.id, event.namaAcara) }
                            )
                        } else {
                            val (tileColor, iconRes) = when (index % 3) {
                                1 -> PastelPink to R.drawable.ic_heart
                                2 -> PastelYellow to R.drawable.ic_party_popper
                                else -> PastelMint to R.drawable.ic_flower2
                            }
                            PrototypeCard(
                                onClick = { onSelectEvent(event.id, event.namaAcara) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    PrototypePastelIconTile(
                                        iconRes = iconRes,
                                        containerColor = tileColor,
                                        iconTint = InkPrimary,
                                        size = 54.dp,
                                        iconSize = 24.dp,
                                        cornerRadius = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.namaMempelai,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "${event.kategori} · ${formatDateIndonesian(event.tanggal)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                        Text(
                                            text = event.lokasi,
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

            Spacer(modifier = Modifier.height(10.dp))
            PrototypeTonalButton(
                text = "Cek status dengan kode",
                trailingIconRes = R.drawable.ic_key_round_5838eb,
                onClick = onCheckCodeClick
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
