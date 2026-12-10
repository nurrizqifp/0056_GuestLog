package com.rizqi.guestlog.repositori

import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CreateUserRequest
import com.rizqi.guestlog.modeldata.DeletedResponse
import com.rizqi.guestlog.modeldata.UpdateUserRequest
import com.rizqi.guestlog.modeldata.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface UserRepository {
    suspend fun getUsers(status: String? = null, query: String? = null): ApiResult<List<UserDto>>
    suspend fun createMempelaiUser(name: String, email: String, password: String): ApiResult<UserDto>
    suspend fun updateUser(
        id: Int,
        name: String? = null,
        email: String? = null,
        status: String? = null
    ): ApiResult<UserDto>
    suspend fun deleteUser(id: Int): ApiResult<DeletedResponse>
}

class NetworkUserRepository(
    private val apiService: GuestLogApiService
) : UserRepository {
    override suspend fun getUsers(status: String?, query: String?): ApiResult<List<UserDto>> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall {
                apiService.getUsers(
                    status = status?.takeIf { it.isNotBlank() },
                    query = query?.takeIf { it.isNotBlank() }
                )
            }
        }

    override suspend fun createMempelaiUser(
        name: String,
        email: String,
        password: String
    ): ApiResult<UserDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.createUser(CreateUserRequest(name.trim(), email.trim(), password))
        }
    }

    override suspend fun updateUser(
        id: Int,
        name: String?,
        email: String?,
        status: String?
    ): ApiResult<UserDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.updateUser(
                id,
                UpdateUserRequest(
                    nama = name?.trim(),
                    email = email?.trim(),
                    status = status
                )
            )
        }
    }

    override suspend fun deleteUser(id: Int): ApiResult<DeletedResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.deleteUser(id) }
        }
}
