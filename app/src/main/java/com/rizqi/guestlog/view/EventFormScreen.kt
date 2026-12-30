package com.rizqi.guestlog.view

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizqi.guestlog.R
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.CrimsonError
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.SoftRoseBg
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary
import com.rizqi.guestlog.viewmodel.EventViewModel
import com.rizqi.guestlog.viewmodel.GuestLogViewModelProvider
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormScreen(
    eventId: Int?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EventViewModel = viewModel(factory = GuestLogViewModelProvider.Factory)
) {
    val state by viewModel.formState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isEditing = eventId != null && eventId > 0

    LaunchedEffect(eventId) {
        viewModel.initForm(eventId)
    }

    LaunchedEffect(state.savedSuccess) {
        if (state.savedSuccess) {
            onNavigateBack()
        }
    }

    var mempelaiExpanded by remember { mutableStateOf(false) }
    var showAddressPicker by remember { mutableStateOf(false) }

    val fieldColors = prototypeTextFieldColors()

    Scaffold(
        containerColor = BgLavenderWhite,
        topBar = {
            GuestLogTopAppBar(
                title = if (isEditing) "Ubah acara" else "Buat acara",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (state.isLoadingOptions) {
            LoadingView(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        val form = state.form
        val selectedMempelai = state.mempelaiUsers.firstOrNull { it.id == form.mempelaiId }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp)
        ) {
            FormFieldLabel("Nama acara")
            OutlinedTextField(
                value = form.namaAcara,
                onValueChange = { v -> viewModel.updateForm { it.copy(namaAcara = v) } },
                placeholder = { Text("Contoh: Akad & Resepsi") },
                leadingIcon = { FieldIcon(R.drawable.ic_calendar_heart_5838eb) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = state.fieldErrors["namaAcara"] != null,
                supportingText = state.fieldErrors["namaAcara"]?.let { { Text(it) } },
                shape = RoundedCornerShape(20.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            FormFieldLabel("Nama mempelai")
            OutlinedTextField(
                value = form.namaMempelai,
                onValueChange = { v -> viewModel.updateForm { it.copy(namaMempelai = v) } },
                placeholder = { Text("Contoh: Nadya & Ilham") },
                leadingIcon = { FieldIcon(R.drawable.ic_heart_5838eb) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = state.fieldErrors["namaMempelai"] != null,
                supportingText = state.fieldErrors["namaMempelai"]?.let { { Text(it) } },
                shape = RoundedCornerShape(20.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            FormFieldLabel("Akun mempelai")
            ExposedDropdownMenuBox(
                expanded = mempelaiExpanded,
                onExpandedChange = { mempelaiExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedMempelai?.let { "${it.nama} (${it.email})" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Pilih akun mempelai aktif") },
                    leadingIcon = { FieldIcon(R.drawable.ic_user_round_5838eb) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mempelaiExpanded) },
                    isError = state.fieldErrors["mempelaiId"] != null,
                    supportingText = state.fieldErrors["mempelaiId"]?.let { { Text(it) } },
                    shape = RoundedCornerShape(20.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = mempelaiExpanded,
                    onDismissRequest = { mempelaiExpanded = false },
                    containerColor = SurfaceWhite
                ) {
                    state.mempelaiUsers.forEach { user ->
                        DropdownMenuItem(
                            text = { Text("${user.nama} (${user.email})") },
                            onClick = {
                                viewModel.updateForm { it.copy(mempelaiId = user.id) }
                                mempelaiExpanded = false
                            }
                        )
                    }
                }
            }

            FormFieldLabel("Kategori")
            PrototypeSegmentedTab(
                options = state.categories.map { it.id.toString() to it.namaKategori },
                selected = form.kategoriId?.toString(),
                onSelect = { selectedId ->
                    selectedId?.toIntOrNull()?.let { id ->
                        viewModel.updateForm { it.copy(kategoriId = id) }
                    }
                }
            )
            state.fieldErrors["kategoriId"]?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonError
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FormFieldLabel("Tanggal")
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val base = runCatching { LocalDate.parse(form.tanggal) }
                                    .getOrElse { LocalDate.now() }
                                val safeBase = if (base.isBefore(LocalDate.now())) LocalDate.now() else base
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        val iso = String.format(
                                            Locale.ROOT,
                                            "%04d-%02d-%02d",
                                            year,
                                            month + 1,
                                            day
                                        )
                                        viewModel.updateForm { it.copy(tanggal = iso) }
                                    },
                                    safeBase.year,
                                    safeBase.monthValue - 1,
                                    safeBase.dayOfMonth
                                ).apply {
                                    datePicker.minDate = System.currentTimeMillis() - 1000L
                                }.show()
                            }
                    ) {
                        OutlinedTextField(
                            value = form.tanggal,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            placeholder = { Text("YYYY-MM-DD") },
                            leadingIcon = { FieldIcon(R.drawable.ic_calendar_days_5838eb) },
                            singleLine = true,
                            isError = state.fieldErrors["tanggal"] != null,
                            supportingText = state.fieldErrors["tanggal"]?.let { { Text(it) } },
                            shape = RoundedCornerShape(20.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Column(modifier = Modifier.weight(0.85f)) {
                    FormFieldLabel("Waktu")
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val base = runCatching { LocalTime.parse(form.waktu.take(5)) }
                                    .getOrElse { LocalTime.of(9, 0) }
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        val hhmm = String.format(Locale.ROOT, "%02d:%02d", hour, minute)
                                        viewModel.updateForm { it.copy(waktu = hhmm) }
                                    },
                                    base.hour,
                                    base.minute,
                                    true
                                ).show()
                            }
                    ) {
                        OutlinedTextField(
                            value = form.waktu,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            placeholder = { Text("HH:mm") },
                            leadingIcon = { FieldIcon(R.drawable.ic_clock3_5838eb) },
                            singleLine = true,
                            isError = state.fieldErrors["waktu"] != null,
                            supportingText = state.fieldErrors["waktu"]?.let { { Text(it) } },
                            shape = RoundedCornerShape(20.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            FormFieldLabel("Alamat")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAddressPicker = true }
            ) {
                OutlinedTextField(
                    value = form.alamat,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    placeholder = { Text("Pilih Provinsi, Kab/Kota, Kecamatan, Kel/Desa") },
                    leadingIcon = { FieldIcon(R.drawable.ic_map_pin_5838eb) },
                    trailingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_down_5838eb),
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    maxLines = 3,
                    isError = state.fieldErrors["alamat"] != null,
                    supportingText = {
                        Text(
                            state.fieldErrors["alamat"]
                                ?: "Ketuk untuk memilih wilayah resmi secara berurutan"
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FormFieldLabel("Lokasi")
            OutlinedTextField(
                value = form.lokasi,
                onValueChange = { v -> viewModel.updateForm { it.copy(lokasi = v) } },
                placeholder = { Text("Contoh: Gedung Serbaguna Kartika, Hotel Tentrem, atau Kediaman Mempelai") },
                leadingIcon = { FieldIcon(R.drawable.ic_map_pin_5838eb) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = state.fieldErrors["lokasi"] != null,
                supportingText = {
                    Text(state.fieldErrors["lokasi"] ?: "Nama gedung, hotel, masjid, atau tempat acara")
                },
                shape = RoundedCornerShape(20.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            FormFieldLabel("Deskripsi (opsional)")
            OutlinedTextField(
                value = form.deskripsi,
                onValueChange = { v -> viewModel.updateForm { it.copy(deskripsi = v) } },
                placeholder = { Text("Informasi tambahan untuk acara") },
                maxLines = 3,
                isError = state.fieldErrors["deskripsi"] != null,
                supportingText = state.fieldErrors["deskripsi"]?.let { { Text(it) } },
                shape = RoundedCornerShape(20.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            if (isEditing) {
                FormFieldLabel("Status acara")
                PrototypeSegmentedTab(
                    options = listOf(
                        "AKTIF" to "Aktif",
                        "ARSIP" to "Arsip"
                    ),
                    selected = form.status,
                    onSelect = { selected ->
                        if (selected != null) {
                            viewModel.updateForm { it.copy(status = selected) }
                        }
                    }
                )
            }

            if (state.errorMessage != null) {
                Surface(
                    color = SoftRoseBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = CrimsonError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PrototypePrimaryButton(
                text = "Simpan acara",
                trailingIconRes = R.drawable.ic_check_ffffff,
                isLoading = state.isSaving,
                onClick = viewModel::saveEvent
            )
        }
    }

    if (showAddressPicker) {
        AddressRegionPickerDialog(
            regions = state.regions,
            initialProvince = state.selectedProvince,
            initialRegency = state.selectedRegency,
            initialDistrict = state.selectedDistrict,
            initialVillage = state.selectedVillage,
            onLoadVillages = viewModel::loadVillages,
            onAddressSelected = { prov, reg, dist, vill ->
                viewModel.selectAddress(prov, reg, dist, vill)
                showAddressPicker = false
            },
            onDismiss = { showAddressPicker = false }
        )
    }
}

@Composable
private fun FormFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = InkPrimary
    )
}

@Composable
private fun FieldIcon(iconRes: Int) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        tint = VioletPrimary,
        modifier = Modifier.size(20.dp)
    )
}
