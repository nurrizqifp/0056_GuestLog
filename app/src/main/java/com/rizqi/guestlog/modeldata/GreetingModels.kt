package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class GuestGreetingDto(
    val ucapan: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class UpsertGreetingRequest(
    val ucapan: String
)

@Serializable
data class MempelaiGreetingDto(
    val id: Int,
    val namaTamu: String,
    val ucapan: String,
    val updatedAt: String? = null
)
