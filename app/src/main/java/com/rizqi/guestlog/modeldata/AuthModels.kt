package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    val refreshToken: String? = null
)

@Serializable
data class AuthUserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val status: String
)

@Serializable
data class LoginDataDto(
    val accessToken: String,
    val refreshToken: String,
    val user: AuthUserDto
)

@Serializable
data class RefreshDataDto(
    val accessToken: String,
    val refreshToken: String
)

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: Int,
    val name: String,
    val email: String,
    val role: String
)
