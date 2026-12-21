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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.PastelYellow

private data class GuideStep(
    val iconRes: Int,
    val tileColor: Color,
    val title: String,
    val body: String
)

@Composable
fun GuideScreen(
    role: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heading: String
    val steps: List<GuideStep>

    when (role.uppercase()) {
        "PANITIA" -> {
            heading = "Untuk panitia"
            steps = listOf(
                GuideStep(
                    iconRes = R.drawable.ic_users_round,
                    tileColor = PastelMint,
                    title = "Aktifkan akun",
                    body = "Buka Akun dan pilih mempelai yang menunggu aktivasi."
                ),
                GuideStep(
                    iconRes = R.drawable.ic_calendar_plus,
                    tileColor = PastelYellow,
                    title = "Siapkan acara",
                    body = "Pilih kategori dan hubungkan acara ke akun mempelai."
                ),
                GuideStep(
                    iconRes = R.drawable.ic_clipboard_check,
                    tileColor = PastelPink,
                    title = "Periksa bukti",
                    body = "Cocokkan undangan di Verifikasi. Sertakan alasan jika menolak."
                )
            )
        }
        "MEMPELAI" -> {
            heading = "Untuk mempelai"
            steps = listOf(
                GuideStep(
                    iconRes = R.drawable.ic_calendar_heart,
                    tileColor = PastelPink,
                    title = "Buka acaramu",
                    body = "Pilih acara milikmu untuk melihat kehadiran dan ucapan."
                ),
                GuideStep(
                    iconRes = R.drawable.ic_message_circle_heart,
                    tileColor = PastelYellow,
                    title = "Baca ucapan",
                    body = "Cari nama tamu untuk menemukan pesannya."
                ),
                GuideStep(
                    iconRes = R.drawable.ic_download,
                    tileColor = PastelMint,
                    title = "Simpan daftar",
                    body = "Ketuk Unduh CSV di menu Tamu. Buka kembali lewat Berkas."
                )
            )
        }
        else -> {
            heading = "Untuk tamu"
            steps = listOf(
                GuideStep(
                    iconRes = R.drawable.ic_ticket_check,
                    tileColor = PastelYellow,
                    title = "Pilih acara",
                    body = "Isi nama dan jumlah orang, lalu lampirkan bukti undangan."
                ),
                GuideStep(
                    iconRes = R.drawable.ic_key_round,
                    tileColor = LavenderSoft,
                    title = "Simpan kode",
                    body = "Ambil tangkapan layar. Kode hanya muncul sekali dan diperlukan untuk mengecek status."
                ),
                GuideStep(
                    iconRes = R.drawable.ic_message_circle_heart,
                    tileColor = PastelPink,
                    title = "Kirim ucapan",
                    body = "Setelah terverifikasi, kamu bisa menulis ucapan untuk mempelai."
                )
            )
        }
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogTopAppBar(
                title = "Panduan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = heading,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                steps.forEach { step ->
                    PrototypeCard {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            PrototypePastelIconTile(
                                iconRes = step.iconRes,
                                containerColor = step.tileColor,
                                iconTint = InkPrimary,
                                size = 50.dp,
                                iconSize = 24.dp,
                                cornerRadius = 16.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = step.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            PrototypePrimaryButton(
                text = "Mengerti",
                trailingIconRes = R.drawable.ic_check_ffffff,
                onClick = onNavigateBack
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
