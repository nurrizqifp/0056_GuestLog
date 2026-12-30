package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
internal fun CreateUserDialog(
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onClearFieldError: (String) -> Unit,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val fieldColors = prototypeTextFieldColors(containerColor = BgLavenderWhite)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = "Tambah akun mempelai", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        onClearFieldError("nama")
                    },
                    label = { Text("Nama lengkap") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    isError = fieldErrors["nama"] != null,
                    supportingText = fieldErrors["nama"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        onClearFieldError("email")
                    },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = fieldErrors["email"] != null,
                    supportingText = fieldErrors["email"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        onClearFieldError("password")
                    },
                    label = { Text("Kata sandi") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPassword) "Sembunyikan" else "Tampilkan",
                                tint = VioletPrimary
                            )
                        }
                    },
                    isError = fieldErrors["password"] != null,
                    supportingText = fieldErrors["password"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!dialogError.isNullOrBlank()) {
                    Text(text = dialogError, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, password) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) {
                Text(text = "Buat akun", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Batal", color = InkMuted) }
        }
    )
}

@Composable
internal fun EditUserDialog(
    user: UserDto,
    isSubmitting: Boolean,
    dialogError: String?,
    fieldErrors: Map<String, String>,
    onClearFieldError: (String) -> Unit,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(user) { mutableStateOf(user.nama) }
    var email by remember(user) { mutableStateOf(user.email) }
    var status by remember(user) { mutableStateOf(user.status) }

    val fieldColors = prototypeTextFieldColors(containerColor = BgLavenderWhite)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = "Ubah akun mempelai", fontWeight = FontWeight.Bold, color = InkPrimary)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        onClearFieldError("nama")
                    },
                    label = { Text("Nama lengkap") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    isError = fieldErrors["nama"] != null,
                    supportingText = fieldErrors["nama"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        onClearFieldError("email")
                    },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = fieldErrors["email"] != null,
                    supportingText = fieldErrors["email"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Status akun",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                )
                PrototypeSegmentedTab(
                    options = listOf(
                        "MENUNGGU_AKTIVASI" to "Menunggu",
                        "AKTIF" to "Aktif",
                        "NONAKTIF" to "Nonaktif"
                    ),
                    selected = status,
                    onSelect = { if (it != null) status = it }
                )
                if (!dialogError.isNullOrBlank()) {
                    Text(text = dialogError, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, status) },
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
