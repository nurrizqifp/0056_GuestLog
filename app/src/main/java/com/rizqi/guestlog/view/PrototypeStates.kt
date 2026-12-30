package com.rizqi.guestlog.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
fun LoadingView(
    message: String = stringResource(R.string.loading_message),
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = VioletPrimary,
                strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
        }
    }
}

@Composable
fun ErrorRetryView(
    message: String,
    onRetry: () -> Unit,
    onSecondaryAction: (() -> Unit)? = null,
    secondaryLabel: String = "Kembali",
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .background(BgLavenderWhite)
            .padding(horizontal = 24.dp)
    ) {
        PrototypeSparkleBadge(
            iconRes = R.drawable.ic_wifi_off_b92d4b,
            containerColor = SoftRoseBg,
            iconTint = CrimsonError
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Koneksi terputus",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = InkMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        PrototypePrimaryButton(
            text = "Coba lagi",
            trailingIconRes = R.drawable.ic_rotate_cw_ffffff,
            onClick = onRetry
        )
        if (onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            PrototypeTonalButton(
                text = secondaryLabel,
                trailingIconRes = R.drawable.ic_arrow_left_5838eb,
                onClick = onSecondaryAction
            )
        }
    }
}

@Composable
fun EmptyStateView(
    message: String = stringResource(R.string.empty_data),
    title: String = "Belum ada data",
    iconRes: Int = R.drawable.ic_calendar_days_5838eb,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(28.dp)
    ) {
        PrototypePastelIconTile(
            iconRes = iconRes,
            containerColor = LavenderSoft,
            iconTint = VioletPrimary,
            size = 72.dp,
            iconSize = 32.dp,
            cornerRadius = 24.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center
        )
    }
}
