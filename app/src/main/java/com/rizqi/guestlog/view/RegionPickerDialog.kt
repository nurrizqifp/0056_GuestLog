package com.rizqi.guestlog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rizqi.guestlog.R
import com.rizqi.guestlog.modeldata.IndonesiaRegions
import com.rizqi.guestlog.modeldata.RegionItem
import com.rizqi.guestlog.ui.theme.BgLavenderWhite
import com.rizqi.guestlog.ui.theme.InkMuted
import com.rizqi.guestlog.ui.theme.InkPrimary
import com.rizqi.guestlog.ui.theme.LavenderSoft
import com.rizqi.guestlog.ui.theme.SurfaceWhite
import com.rizqi.guestlog.ui.theme.VioletPrimary

@Composable
internal fun AddressRegionPickerDialog(
    regions: IndonesiaRegions,
    initialProvince: RegionItem?,
    initialRegency: RegionItem?,
    initialDistrict: RegionItem?,
    initialVillage: RegionItem?,
    onLoadVillages: suspend (districtCode: String) -> List<RegionItem>,
    onAddressSelected: (
        province: RegionItem,
        regency: RegionItem,
        district: RegionItem,
        village: RegionItem
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var draftProvince by remember { mutableStateOf(initialProvince) }
    var draftRegency by remember { mutableStateOf(initialRegency) }
    var draftDistrict by remember { mutableStateOf(initialDistrict) }
    var draftVillage by remember { mutableStateOf(initialVillage) }

    var activeStep by remember {
        mutableIntStateOf(
            when {
                initialProvince == null -> 0
                initialRegency == null -> 1
                initialDistrict == null -> 2
                else -> 3
            }
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var villages by remember { mutableStateOf<List<RegionItem>>(emptyList()) }
    var isLoadingVillages by remember { mutableStateOf(false) }

    LaunchedEffect(draftDistrict?.code) {
        val code = draftDistrict?.code
        if (code == null) {
            villages = emptyList()
            isLoadingVillages = false
        } else {
            isLoadingVillages = true
            villages = onLoadVillages(code)
            isLoadingVillages = false
        }
    }

    val tabs = listOf("Provinsi", "Kab/Kota", "Kecamatan", "Kel/Desa")

    val currentItems = when (activeStep) {
        0 -> regions.provinces
        1 -> draftProvince?.let { regions.regenciesOf(it.code) }.orEmpty()
        2 -> draftRegency?.let { regions.districtsOf(it.code) }.orEmpty()
        else -> villages
    }
    val selectedCode = when (activeStep) {
        0 -> draftProvince?.code
        1 -> draftRegency?.code
        2 -> draftDistrict?.code
        else -> draftVillage?.code
    }
    val searchPlaceholder = when (activeStep) {
        0 -> "Cari provinsi..."
        1 -> "Cari kabupaten / kota..."
        2 -> "Cari kecamatan..."
        else -> "Cari kelurahan / desa..."
    }
    val filtered = remember(currentItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) currentItems else currentItems.filter { it.name.contains(q, ignoreCase = true) }
    }
    val breadcrumb = remember(draftProvince, draftRegency, draftDistrict, draftVillage) {
        listOfNotNull(
            draftProvince?.name,
            draftRegency?.name,
            draftDistrict?.name,
            draftVillage?.name
        ).joinToString(" › ")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Pilih alamat",
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tabs.forEachIndexed { index, label ->
                        val isUnlocked = when (index) {
                            0 -> true
                            1 -> draftProvince != null
                            2 -> draftRegency != null
                            else -> draftDistrict != null
                        }
                        val isActive = activeStep == index
                        val bgColor = when {
                            isActive -> VioletPrimary
                            isUnlocked -> LavenderSoft
                            else -> BgLavenderWhite
                        }
                        val textColor = when {
                            isActive -> Color.White
                            isUnlocked -> VioletPrimary
                            else -> InkMuted.copy(alpha = 0.5f)
                        }
                        Surface(
                            onClick = {
                                if (isUnlocked && activeStep != index) {
                                    activeStep = index
                                    searchQuery = ""
                                }
                            },
                            enabled = isUnlocked,
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }

                if (breadcrumb.isNotEmpty()) {
                    Text(
                        text = breadcrumb,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                PrototypeSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = searchPlaceholder
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 220.dp, max = 320.dp)
                ) {
                    when {
                        activeStep == 3 && isLoadingVillages -> {
                            CircularProgressIndicator(
                                color = VioletPrimary,
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.Center)
                            )
                        }
                        filtered.isEmpty() -> {
                            Text(
                                text = "Wilayah tidak ditemukan",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(filtered, key = { it.code }) { item ->
                                    val isSelected = item.code == selectedCode
                                    Surface(
                                        onClick = {
                                            when (activeStep) {
                                                0 -> {
                                                    draftProvince = item
                                                    draftRegency = null
                                                    draftDistrict = null
                                                    draftVillage = null
                                                    searchQuery = ""
                                                    activeStep = 1
                                                }
                                                1 -> {
                                                    draftRegency = item
                                                    draftDistrict = null
                                                    draftVillage = null
                                                    searchQuery = ""
                                                    activeStep = 2
                                                }
                                                2 -> {
                                                    draftDistrict = item
                                                    draftVillage = null
                                                    searchQuery = ""
                                                    activeStep = 3
                                                }
                                                else -> {
                                                    draftVillage = item
                                                    val p = draftProvince
                                                    val r = draftRegency
                                                    val d = draftDistrict
                                                    if (p != null && r != null && d != null) {
                                                        onAddressSelected(p, r, d, item)
                                                    }
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSelected) LavenderSoft else Color.Transparent,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                        ) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) VioletPrimary else InkPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_check_5838eb),
                                                    contentDescription = null,
                                                    tint = VioletPrimary,
                                                    modifier = Modifier
                                                        .padding(start = 8.dp)
                                                        .size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Tutup", color = InkMuted)
            }
        }
    )
}
