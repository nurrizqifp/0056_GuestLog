package com.rizqi.guestlog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
internal fun GuestCodeTicketContent(
    confirmationCode: String,
    snackbarHostState: SnackbarHostState,
    onCopyCode: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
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

            Surface(
                color = VioletPrimary,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCopyCode)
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
                        text = confirmationCode,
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
                onClick = onDone
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
internal fun AttendanceChoiceChip(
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
