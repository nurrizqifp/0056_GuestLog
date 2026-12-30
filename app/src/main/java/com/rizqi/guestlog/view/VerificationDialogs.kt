package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
internal fun ManualAttendanceDialog(
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onClearFieldError: (String) -> Unit,
    onSave: (String, String, Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var statusHadir by remember { mutableStateOf("HADIR") }
    var jumlahOrang by remember { mutableIntStateOf(1) }
    var alasan by remember { mutableStateOf("") }

    val fieldColors = prototypeTextFieldColors(containerColor = BgLavenderWhite)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = "Input kehadiran manual", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        onClearFieldError("namaTamu")
                    },
                    label = { Text("Nama tamu") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    isError = fieldErrors["namaTamu"] != null,
                    supportingText = fieldErrors["namaTamu"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                PrototypeSegmentedTab(
                    options = listOf(
                        "HADIR" to "Hadir",
                        "TIDAK_HADIR" to "Tidak hadir"
                    ),
                    selected = statusHadir,
                    onSelect = { selected ->
                        if (selected != null) {
                            statusHadir = selected
                            if (selected == "TIDAK_HADIR") {
                                jumlahOrang = 1
                                onClearFieldError("jumlahOrang")
                            }
                        }
                    }
                )

                if (statusHadir == "TIDAK_HADIR") {
                    PrototypeInfoBanner(
                        text = "Jumlah orang otomatis 1 untuk status Tidak hadir.",
                        iconRes = R.drawable.ic_info_5838eb
                    )
                } else {
                    GuestCountStepper(
                        count = jumlahOrang,
                        onCountChange = {
                            jumlahOrang = it
                            onClearFieldError("jumlahOrang")
                        },
                        errorText = fieldErrors["jumlahOrang"]
                    )
                }

                OutlinedTextField(
                    value = alasan,
                    onValueChange = {
                        alasan = it
                        onClearFieldError("alasan")
                    },
                    label = { Text("Catatan / alasan manual") },
                    maxLines = 2,
                    isError = fieldErrors["alasan"] != null,
                    supportingText = fieldErrors["alasan"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!dialogError.isNullOrBlank()) {
                    Text(
                        text = dialogError,
                        color = CrimsonError,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nama, statusHadir, jumlahOrang, alasan) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) {
                Text(text = "Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Batal", color = InkMuted) }
        }
    )
}

@Composable
internal fun RejectReasonDialog(
    errorText: String?,
    isSubmitting: Boolean,
    onClearError: () -> Unit,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = "Alasan penolakan", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        onClearError()
                    },
                    placeholder = { Text("Contoh: Foto undangan kurang jelas") },
                    maxLines = 3,
                    isError = !errorText.isNullOrBlank(),
                    supportingText = errorText?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = prototypeTextFieldColors(
                        containerColor = BgLavenderWhite,
                        focusedBorderColor = CrimsonError
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
            ) {
                Text(text = "Tolak pengajuan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Batal", color = InkMuted) }
        }
    )
}
