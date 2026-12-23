package com.seen.app.data.api

import com.seen.app.util.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit 客户端单例
 *
 * 服务器地址统一由 [ServerConfig] 管理。
 * 开发环境默认 http://10.0.2.2:8001/（模拟器映射到本机 localhost）
 * 生产环境在 ServerConfig 中修改。
 */
object RetrofitClient {

    private var tokenManager: TokenManager? = null
    private var retrofit: Retrofit? = null
    private var apiService: ApiService? = null

    fun init(tokenManager: TokenManager) {
        this.tokenManager = tokenManager
        this.retrofit = null
        this.apiService = null
    }

    private fun buildClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (ServerConfig.BASE_URL.contains("10.0.2.2"))
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.HEADERS // 生产环境只打 header，不泄露 body
        }

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val token = tokenManager?.getToken()
                val request = if (token != null) {
                    original.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    original
                }
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun getApiService(): ApiService {
        if (apiService == null) {
            retrofit = Retrofit.Builder()
                .baseUrl(ServerConfig.BASE_URL)
                .client(buildClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            apiService = retrofit!!.create(ApiService::class.java)
        }
        return apiService!!
    }

    /**
     * Token 变更后重建 Retrofit（登录/登出时调用）
     */
    fun rebuild() {
        retrofit = null
        apiService = null
    }
}
