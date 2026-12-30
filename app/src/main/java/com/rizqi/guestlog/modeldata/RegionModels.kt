package com.rizqi.guestlog.modeldata

data class RegionItem(
    val code: String,
    val name: String
)

data class IndonesiaRegions(
    val provinces: List<RegionItem> = emptyList(),
    val regenciesByProvince: Map<String, List<RegionItem>> = emptyMap(),
    val districtsByRegency: Map<String, List<RegionItem>> = emptyMap()
) {
    fun regenciesOf(provinceCode: String): List<RegionItem> =
        regenciesByProvince[provinceCode].orEmpty()

    fun districtsOf(regencyCode: String): List<RegionItem> =
        districtsByRegency[regencyCode].orEmpty()
}

fun composeEventAddress(
    villageName: String,
    districtName: String,
    regencyName: String,
    provinceName: String
): String = "$villageName, Kec. $districtName, $regencyName, $provinceName".take(200)

data class ParsedEventAddress(
    val province: RegionItem? = null,
    val regency: RegionItem? = null,
    val district: RegionItem? = null,
    val villageName: String? = null
)

fun parseStructuredAddress(
    alamat: String?,
    regions: IndonesiaRegions
): ParsedEventAddress {
    val cleanAlamat = alamat?.trim().orEmpty()
    if (cleanAlamat.isEmpty()) return ParsedEventAddress()

    val parts = cleanAlamat.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.size < 4) return ParsedEventAddress()

    val provincePart = parts.last()
    val regencyPart = parts[parts.size - 2]
    val districtPart = parts[parts.size - 3].removePrefix("Kec. ").removePrefix("kec. ").trim()
    val villagePart = parts.dropLast(3).joinToString(", ").trim()

    val province = regions.provinces.firstOrNull { it.name.equals(provincePart, ignoreCase = true) }
    val regency = province?.let { prov ->
        regions.regenciesOf(prov.code).firstOrNull { it.name.equals(regencyPart, ignoreCase = true) }
    }
    val district = regency?.let { reg ->
        regions.districtsOf(reg.code).firstOrNull { it.name.equals(districtPart, ignoreCase = true) }
    }

    return ParsedEventAddress(
        province = province,
        regency = regency,
        district = district,
        villageName = villagePart.ifBlank { null }
    )
}
