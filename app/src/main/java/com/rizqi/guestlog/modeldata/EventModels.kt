package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    val id: Int,
    val kategoriId: Int,
    val namaKategori: String? = null,
    val mempelaiId: Int? = null,
    val namaAkunMempelai: String? = null,
    val namaAcara: String,
    val namaMempelai: String,
    val tanggal: String,
    val waktu: String,
    val lokasi: String,
    val alamat: String? = null,
    val deskripsi: String? = null,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class PublicEventDto(
    val id: Int,
    val namaAcara: String,
    val namaMempelai: String,
    val tanggal: String,
    val waktu: String,
    val lokasi: String,
    val kategori: String
)

@Serializable
data class CreateEventRequest(
    val kategoriId: Int,
    val mempelaiId: Int,
    val namaAcara: String,
    val namaMempelai: String,
    val tanggal: String,
    val waktu: String,
    val lokasi: String,
    val alamat: String? = null,
    val deskripsi: String? = null
)

@Serializable
data class UpdateEventRequest(
    val kategoriId: Int? = null,
    val mempelaiId: Int? = null,
    val namaAcara: String? = null,
    val namaMempelai: String? = null,
    val tanggal: String? = null,
    val waktu: String? = null,
    val lokasi: String? = null,
    val alamat: String? = null,
    val deskripsi: String? = null,
    val status: String? = null
)

data class EventFormState(
    val id: Int? = null,
    val kategoriId: Int? = null,
    val mempelaiId: Int? = null,
    val namaAcara: String = "",
    val namaMempelai: String = "",
    val tanggal: String = "",
    val waktu: String = "",
    val lokasi: String = "",
    val alamat: String = "",
    val deskripsi: String = "",
    val status: String = "AKTIF",
    val originalTanggal: String? = null,
    val originalWaktu: String? = null
)

fun EventDto.toFormState(): EventFormState = EventFormState(
    id = id,
    kategoriId = kategoriId,
    mempelaiId = mempelaiId,
    namaAcara = namaAcara,
    namaMempelai = namaMempelai,
    tanggal = tanggal,
    waktu = waktu.take(5),
    lokasi = lokasi,
    alamat = alamat.orEmpty(),
    deskripsi = deskripsi.orEmpty(),
    status = status,
    originalTanggal = tanggal,
    originalWaktu = waktu.take(5)
)

fun EventFormState.toCreateRequest(): CreateEventRequest = CreateEventRequest(
    kategoriId = requireNotNull(kategoriId),
    mempelaiId = requireNotNull(mempelaiId),
    namaAcara = InputValidators.normalizeSpaces(namaAcara),
    namaMempelai = InputValidators.normalizeSpaces(namaMempelai),
    tanggal = tanggal.trim(),
    waktu = waktu.trim(),
    lokasi = InputValidators.normalizeSpaces(lokasi),
    alamat = InputValidators.normalizeSpaces(alamat).ifBlank { null },
    deskripsi = deskripsi.trim().ifBlank { null }
)

fun EventFormState.toUpdateRequest(): UpdateEventRequest = UpdateEventRequest(
    kategoriId = kategoriId,
    mempelaiId = mempelaiId,
    namaAcara = InputValidators.normalizeSpaces(namaAcara),
    namaMempelai = InputValidators.normalizeSpaces(namaMempelai),
    tanggal = tanggal.trim(),
    waktu = waktu.trim(),
    lokasi = InputValidators.normalizeSpaces(lokasi),
    alamat = InputValidators.normalizeSpaces(alamat).ifBlank { null },
    deskripsi = deskripsi.trim().ifBlank { null },
    status = status
)

fun resolveTargetEvent(
    events: List<EventDto>,
    requestedId: Int?,
    currentId: Int
): EventDto? {
    val preferredId = when {
        requestedId != null && requestedId > 0 -> requestedId
        currentId > 0 -> currentId
        else -> null
    }
    return preferredId?.let { id -> events.firstOrNull { it.id == id } }
        ?: events.firstOrNull { it.status == "AKTIF" }
        ?: events.firstOrNull()
}
