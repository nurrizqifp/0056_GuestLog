package com.rizqi.guestlog.repositori

import android.app.Application
import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.rizqi.guestlog.BuildConfig
import com.rizqi.guestlog.apiservice.AuthApiService
import com.rizqi.guestlog.apiservice.AuthInterceptor
import com.rizqi.guestlog.apiservice.GetRetryInterceptor
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.apiservice.TokenRefreshAuthenticator
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val tokenDataStore: TokenDataStore
    val authRepository: AuthRepository
    val categoryRepository: CategoryRepository
    val userRepository: UserRepository
    val eventRepository: EventRepository
    val attendanceRepository: AttendanceRepository
    val greetingRepository: GreetingRepository
    val localFileRepository: LocalFileRepository
    val regionRepository: RegionRepository
}

class DefaultContainerApp(
    private val appContext: Context
) : ContainerApp {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
    }

    override val tokenDataStore: TokenDataStore by lazy {
        TokenDataStore(appContext)
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
        }
    }

    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(createLoggingInterceptor())
            .build()
    }

    private val authApiService: AuthApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(refreshClient)
            .build()
            .create(AuthApiService::class.java)
    }

    private val mainClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(GetRetryInterceptor(maxRetries = 2))
            .addInterceptor(AuthInterceptor(tokenDataStore))
            .authenticator(TokenRefreshAuthenticator(tokenDataStore, authApiService))
            .addInterceptor(createLoggingInterceptor())
            .build()
    }

    private val apiService: GuestLogApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(mainClient)
            .build()
            .create(GuestLogApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(apiService, tokenDataStore)
    }

    override val categoryRepository: CategoryRepository by lazy {
        NetworkCategoryRepository(apiService)
    }

    override val userRepository: UserRepository by lazy {
        NetworkUserRepository(apiService)
    }

    override val eventRepository: EventRepository by lazy {
        NetworkEventRepository(apiService)
    }

    override val attendanceRepository: AttendanceRepository by lazy {
        NetworkAttendanceRepository(apiService, appContext)
    }

    override val greetingRepository: GreetingRepository by lazy {
        NetworkGreetingRepository(apiService)
    }

    override val localFileRepository: LocalFileRepository by lazy {
        AndroidLocalFileRepository(appContext)
    }

    override val regionRepository: RegionRepository by lazy {
        AssetRegionRepository(appContext)
    }
}

class GuestLogApplication : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(applicationContext)
    }
}
