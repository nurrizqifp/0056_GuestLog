package com.rizqi.guestlog.repositori

import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.modeldata.CategoryUpsertRequest
import com.rizqi.guestlog.modeldata.DeletedResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface CategoryRepository {
    suspend fun getCategories(query: String? = null): ApiResult<List<CategoryDto>>
    suspend fun createCategory(name: String, description: String?): ApiResult<CategoryDto>
    suspend fun updateCategory(id: Int, name: String, description: String?): ApiResult<CategoryDto>
    suspend fun deleteCategory(id: Int): ApiResult<DeletedResponse>
}

class NetworkCategoryRepository(
    private val apiService: GuestLogApiService
) : CategoryRepository {
    override suspend fun getCategories(query: String?): ApiResult<List<CategoryDto>> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall {
                apiService.getCategories(query?.takeIf { it.isNotBlank() })
            }
        }

    override suspend fun createCategory(name: String, description: String?): ApiResult<CategoryDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall {
                apiService.createCategory(
                    CategoryUpsertRequest(
                        namaKategori = name.trim(),
                        deskripsi = description?.trim()?.ifBlank { null }
                    )
                )
            }
        }

    override suspend fun updateCategory(
        id: Int,
        name: String,
        description: String?
    ): ApiResult<CategoryDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.updateCategory(
                id,
                CategoryUpsertRequest(
                    namaKategori = name.trim(),
                    deskripsi = description?.trim()?.ifBlank { null }
                )
            )
        }
    }

    override suspend fun deleteCategory(id: Int): ApiResult<DeletedResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.deleteCategory(id) }
        }
}
