package com.rizqi.guestlog.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderHero
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.PastelMint
import com.rizqi.guestlog.ui.theme.PastelPink
import com.rizqi.guestlog.ui.theme.PastelYellow
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
fun ModeSelectScreen(
    onGuestSubmitClick: () -> Unit,
    onGuestCheckCodeClick: () -> Unit,
    onMempelaiLoginClick: () -> Unit,
    onPanitiaLoginClick: () -> Unit,
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogBrandTopBar(onHelpClick = onHelpClick)
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Hero lavender illustration banner
            Surface(
                color = LavenderHero,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.ill_wedding_invitation),
                        contentDescription = "Ilustrasi undangan pernikahan",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Masuk sebagai",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Image(
                    painter = painterResource(R.drawable.ic_sparkles_5838eb),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tamu primary violet card
            Surface(
                onClick = onGuestSubmitClick,
                color = VioletPrimary,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    PrototypePastelIconTile(
                        iconRes = R.drawable.ic_ticket_check,
                        containerColor = PastelYellow,
                        iconTint = InkPrimary,
                        size = 56.dp,
                        iconSize = 26.dp,
                        cornerRadius = 18.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tamu",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Tanpa login",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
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

            Spacer(modifier = Modifier.height(14.dp))

            // Mempelai & Panitia 2-column white cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RoleSquareCard(
                    title = "Mempelai",
                    iconRes = R.drawable.ic_heart,
                    tileColor = PastelPink,
                    onClick = onMempelaiLoginClick,
                    modifier = Modifier.weight(1f)
                )
                RoleSquareCard(
                    title = "Panitia",
                    iconRes = R.drawable.ic_clipboard_check,
                    tileColor = PastelMint,
                    onClick = onPanitiaLoginClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Bottom lavender check-code card
            Surface(
                onClick = onGuestCheckCodeClick,
                color = LavenderSoft,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_key_round_5838eb),
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Punya kode?",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        Text(
                            text = "Cek status kehadiran",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = VioletPrimary
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right_5838eb),
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RoleSquareCard(
    title: String,
    iconRes: Int,
    tileColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PrototypeCard(
        onClick = onClick,
        cornerRadius = 26.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                PrototypePastelIconTile(
                    iconRes = iconRes,
                    containerColor = tileColor,
                    iconTint = InkPrimary,
                    size = 54.dp,
                    iconSize = 24.dp,
                    cornerRadius = 18.dp
                )
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_up_right),
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        }
    }
}
