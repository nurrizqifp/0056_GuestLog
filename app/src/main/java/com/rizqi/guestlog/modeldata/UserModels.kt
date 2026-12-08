package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class CreateUserRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class UpdateUserRequest(
    val nama: String? = null,
    val email: String? = null,
    val status: String? = null
)
