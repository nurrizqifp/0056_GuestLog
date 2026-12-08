package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: Int,
    val namaKategori: String,
    val deskripsi: String? = null,
    val jumlahAcara: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class CategoryUpsertRequest(
    val namaKategori: String,
    val deskripsi: String? = null
)
