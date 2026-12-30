package com.rizqi.guestlog.repositori

import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CategoryDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface CategoryRepository {
    suspend fun getCategories(): ApiResult<List<CategoryDto>>
}

class NetworkCategoryRepository(
    private val apiService: GuestLogApiService
) : CategoryRepository {
    override suspend fun getCategories(): ApiResult<List<CategoryDto>> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall {
                apiService.getCategories()
            }
        }
}
