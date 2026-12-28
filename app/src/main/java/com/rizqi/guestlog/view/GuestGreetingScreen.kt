package com.rizqi.guestlog.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CoupleSerifItalicStyle
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.PastelPinkSoft
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.GuestCodeViewModel
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider

@Composable
fun GuestGreetingScreen(
    code: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GuestCodeViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(code) {
        viewModel.checkCode(code)
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Hapus ucapan?",
            message = "Ucapan yang telah kamu kirim akan dihapus.",
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteGreeting()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogTopAppBar(
                title = if (state.hasExistingGreeting) "Ucapan saya" else "Tulis ucapan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    color = PastelPinkSoft,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ill_wedding_invitation),
                            contentDescription = null,
                            modifier = Modifier.width(150.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Untuk mempelai",
                            style = CoupleSerifItalicStyle,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            Box(modifier = Modifier.padding(18.dp)) {
                                if (state.greetingText.isEmpty()) {
                                    Text(
                                        text = "Tuliskan doa dan harapan terbaik untuk kedua mempelai…",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = InkMuted
                                    )
                                }
                                BasicTextField(
                                    value = state.greetingText,
                                    onValueChange = { if (it.length <= 500) viewModel.onGreetingChange(it) },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkPrimary),
                                    cursorBrush = SolidColor(VioletPrimary),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${state.greetingText.length} / 500",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }

                state.fieldErrors["ucapan"]?.let { err ->
                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                }

                Text(
                    text = "Ucapan bisa diubah sebelum hari acara.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            PrototypePrimaryButton(
                text = if (state.hasExistingGreeting) "Simpan ucapan" else "Kirim ucapan",
                trailingIconRes = R.drawable.ic_send_ffffff,
                isLoading = state.isGreetingLoading,
                onClick = viewModel::saveGreeting
            )
            if (state.hasExistingGreeting) {
                Spacer(modifier = Modifier.height(10.dp))
                PrototypeDangerButton(
                    text = "Hapus ucapan",
                    trailingIconRes = R.drawable.ic_trash2_b92d4b,
                    enabled = !state.isGreetingLoading,
                    onClick = { showDeleteConfirm = true }
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
