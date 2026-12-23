package com.seen.app.data.api

import com.seen.app.data.model.*
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── 认证 ──
    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    // ── 用户 ──
    @GET("api/user/me")
    suspend fun getMyProfile(): UserResponse

    @PUT("api/user/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): UserResponse

    // ── 作品 ──
    @POST("api/work")
    suspend fun createWork(@Body request: CreateWorkRequest): WorkResponse

    @GET("api/work/{workId}")
    suspend fun getWorkDetail(@Path("workId") workId: Int): WorkResponse

    @GET("api/work")
    suspend fun getMyWorks(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): PaginatedWorkList

    @PUT("api/work/{workId}")
    suspend fun updateWork(
        @Path("workId") workId: Int,
        @Body request: CreateWorkRequest
    ): WorkResponse

    @DELETE("api/work/{workId}")
    suspend fun deleteWork(@Path("workId") workId: Int): Response<Unit>

    // ── 互动：点赞 ──
    @POST("api/interaction/like/{workId}")
    suspend fun toggleLike(@Path("workId") workId: Int): LikeResponse

    @GET("api/interaction/like/{workId}")
    suspend fun getLikeStatus(@Path("workId") workId: Int): LikeResponse

    // ── 互动：评论 ──
    @POST("api/interaction/comment/{workId}")
    suspend fun addComment(
        @Path("workId") workId: Int,
        @Body request: CreateCommentRequest
    ): CommentResponse

    @GET("api/interaction/comment/{workId}")
    suspend fun getComments(
        @Path("workId") workId: Int,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): CommentListResponse

    @DELETE("api/interaction/comment/{commentId}")
    suspend fun deleteComment(@Path("commentId") commentId: Int): Response<Unit>

    // ── 互动：收藏 ──
    @POST("api/interaction/favorite/{workId}")
    suspend fun toggleFavorite(@Path("workId") workId: Int): FavoriteResponse

    @GET("api/interaction/favorite/{workId}")
    suspend fun getFavoriteStatus(@Path("workId") workId: Int): FavoriteResponse

    @GET("api/interaction/favorite")
    suspend fun getMyFavorites(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50
    ): PaginatedItemList

    // ── 分区 ──
    @POST("api/section")
    suspend fun createSection(@Body request: CreateSectionRequest): SectionResponse

    @GET("api/section/my")
    suspend fun getMySections(): List<SectionResponse>

    @PUT("api/section/{sectionId}")
    suspend fun updateSection(
        @Path("sectionId") sectionId: Int,
        @Body request: CreateSectionRequest
    ): SectionResponse

    @DELETE("api/section/{sectionId}")
    suspend fun deleteSection(@Path("sectionId") sectionId: Int): Response<Unit>

    // ── 展馆 ──
    @GET("api/gallery/{userId}")
    suspend fun getGallery(
        @Path("userId") userId: Int,
        @Query("section_id") sectionId: Int? = null
    ): GalleryResponse

    // ── 看板 ──
    @GET("api/dashboard/stats")
    suspend fun getStats(): StatsResponse

    @GET("api/dashboard/trend")
    suspend fun getTrend(@Query("days") days: Int = 7): TrendResponse

    @GET("api/dashboard/hot-works")
    suspend fun getMyHotWorks(@Query("top_n") topN: Int = 10): List<WorkResponse>

    @GET("api/dashboard/public/hot-works")
    suspend fun getPublicHotWorks(@Query("top_n") topN: Int = 12): List<WorkResponse>

    @GET("api/dashboard/public/ranking")
    suspend fun getRanking(
        @Query("period") period: String = "week",
        @Query("top_n") topN: Int = 20
    ): List<RankingItemResponse>

    // ── 上传 ──
    @Multipart
    @POST("api/upload/image")
    suspend fun uploadImage(@Part image: MultipartBody.Part): UploadResponse
}
