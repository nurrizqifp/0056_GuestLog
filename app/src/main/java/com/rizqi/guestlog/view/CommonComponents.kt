package com.rizqi.guestlog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CoupleSerifItalicStyle
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.StatusNeutralBg
import com.rizqi.guestlog.ui.theme.StatusNeutralText
import com.rizqi.guestlog.ui.theme.StatusPendingBg
import com.rizqi.guestlog.ui.theme.StatusPendingText
import com.rizqi.guestlog.ui.theme.StatusRejectedBg
import com.rizqi.guestlog.ui.theme.StatusRejectedText
import com.rizqi.guestlog.ui.theme.StatusVerifiedBg
import com.rizqi.guestlog.ui.theme.StatusVerifiedText
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
fun PrototypeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color? = BorderSoft,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val border = borderColor?.let { BorderStroke(1.dp, it) }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = containerColor,
            shape = shape,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            color = containerColor,
            shape = shape,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun PrototypeSparkleBadge(
    iconRes: Int,
    containerColor: Color,
    iconTint: Color = InkPrimary,
    size: Dp = 96.dp,
    iconSize: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size + 36.dp)
    ) {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.ic_sparkles_5838eb),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 4.dp)
                .size(28.dp)
        )
        Image(
            painter = painterResource(R.drawable.ic_heart_pink_filled),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 2.dp, y = (-6).dp)
                .size(24.dp)
        )
    }
}

@Composable
fun PrototypePastelIconTile(
    iconRes: Int,
    containerColor: Color,
    iconTint: Color = InkPrimary,
    size: Dp = 50.dp,
    iconSize: Dp = 24.dp,
    cornerRadius: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(cornerRadius),
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun PrototypePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIconRes: Int? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VioletPrimary,
            contentColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (trailingIconRes != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(trailingIconRes),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun PrototypeTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIconRes: Int? = null,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        color = LavenderSoft,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = VioletPrimary
            )
            if (trailingIconRes != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(trailingIconRes),
                    contentDescription = null,
                    tint = VioletPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun PrototypeDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIconRes: Int? = null,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        color = SoftRoseBg,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = CrimsonError
            )
            if (trailingIconRes != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(trailingIconRes),
                    contentDescription = null,
                    tint = CrimsonError,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun PrototypeAddSquareButton(
    onClick: () -> Unit,
    contentDescription: String = "Tambah",
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = VioletPrimary,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.size(46.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_plus_ffffff),
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun PrototypeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSoft),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search_6c687f),
                contentDescription = null,
                tint = InkMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkPrimary),
                    cursorBrush = SolidColor(VioletPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_x_6c687f),
                        contentDescription = "Hapus pencarian",
                        tint = InkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PrototypeSegmentedTab(
    options: List<Pair<String?, String>>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        options.forEach { (value, label) ->
            val isSelected = selected == value
            Surface(
                onClick = { onSelect(value) },
                shape = RoundedCornerShape(24.dp),
                color = if (isSelected) InkPrimary else SurfaceWhite,
                border = if (isSelected) null else BorderStroke(1.dp, BorderSoft),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PrototypeHeroEventCard(
    category: String,
    coupleName: String,
    dateText: String,
    locationText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = VioletPrimary,
        shape = RoundedCornerShape(28.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth(0.66f)
                    .align(Alignment.CenterStart)
            ) {
                Surface(
                    color = PastelYellow,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = coupleName,
                    style = CoupleSerifItalicStyle,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_calendar_days_dcd4ff),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_map_pin_dcd4ff),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = locationText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Image(
                painter = painterResource(R.drawable.ill_wedding_rings),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(116.dp)
            )

            Surface(
                color = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_up_right),
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    containerColor: Color = LavenderSoft,
    textColor: Color = VioletPrimary
) {
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Surface(
        color = containerColor,
        shape = CircleShape,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun PrototypeInfoBanner(
    text: String,
    iconRes: Int = R.drawable.ic_info_5838eb,
    containerColor: Color = LavenderSoft,
    textColor: Color = VioletPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
        }
    }
}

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

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "AKTIF", "TERVERIFIKASI", "HADIR" -> StatusVerifiedBg to StatusVerifiedText
        "MENUNGGU", "MENUNGGU_AKTIVASI" -> StatusPendingBg to StatusPendingText
        "DITOLAK", "NONAKTIF", "TIDAK_HADIR" -> StatusRejectedBg to StatusRejectedText
        else -> StatusNeutralBg to StatusNeutralText
    }
    val label = when (status.uppercase()) {
        "MENUNGGU_AKTIVASI" -> "Menunggu"
        else -> formatStatusLabel(status)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun GuestCountStepper(
    count: Int,
    onCountChange: (Int) -> Unit,
    min: Int = 1,
    max: Int = 10,
    errorText: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Jumlah orang",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = "$min sampai $max",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    onClick = { if (count > min) onCountChange(count - 1) },
                    enabled = count > min,
                    shape = RoundedCornerShape(16.dp),
                    color = LavenderSoft,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_minus_5838eb),
                            contentDescription = "Kurangi",
                            tint = VioletPrimary.copy(alpha = if (count > min) 1f else 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Surface(
                    onClick = { if (count < max) onCountChange(count + 1) },
                    enabled = count < max,
                    shape = RoundedCornerShape(16.dp),
                    color = VioletPrimary,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_plus_ffffff),
                            contentDescription = "Tambah",
                            tint = Color.White.copy(alpha = if (count < max) 1f else 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = CrimsonError,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String = stringResource(R.string.confirm_delete_title),
    message: String,
    confirmLabel: String = stringResource(R.string.btn_delete),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = { Text(text = title, fontWeight = FontWeight.Bold, color = InkPrimary) },
        text = { Text(text = message, color = InkMuted) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
            ) {
                Text(text = confirmLabel, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.btn_cancel), color = InkMuted)
            }
        }
    )
}

@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(BgLavenderWhite)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            PrototypeSparkleBadge(
                iconRes = R.drawable.ic_log_out_5838eb,
                containerColor = LavenderSoft,
                iconTint = VioletPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Keluar dari akun?",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Kamu perlu masuk lagi untuk\nmengelola acara.",
                style = MaterialTheme.typography.bodyLarge,
                color = InkMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.weight(1f))
            PrototypePrimaryButton(
                text = "Keluar",
                trailingIconRes = R.drawable.ic_log_out_ffffff,
                onClick = onConfirm
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrototypeTonalButton(
                text = "Batal",
                onClick = onDismiss
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
