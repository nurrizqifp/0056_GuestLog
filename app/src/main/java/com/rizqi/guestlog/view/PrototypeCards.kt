package com.rizqi.guestlog.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BorderSoft
import com.rizqi.guestlog.ui.theme.CoupleSerifItalicStyle
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelYellow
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
