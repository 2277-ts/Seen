package com.seen.app.data.model

import com.google.gson.annotations.SerializedName

// ── 认证 ──

data class AuthRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    val username: String,
    @SerializedName("user_id") val userId: Int
)

// ── 用户 ──

data class UserResponse(
    val id: Int,
    val username: String,
    val avatar: String?,
    val bio: String?,
    @SerializedName("created_at") val createdAt: String
)

data class UpdateProfileRequest(
    val avatar: String? = null,
    val bio: String? = null
)

// ── 作品 ──

data class WorkResponse(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("section_id") val sectionId: Int?,
    val type: String, // "image" or "text"
    val title: String,
    val description: String?,
    val content: String?,
    val images: String?, // 逗号分隔
    val cover: String?,
    @SerializedName("view_count") val viewCount: Int,
    @SerializedName("like_count") val likeCount: Int,
    @SerializedName("favorite_count") val favoriteCount: Int,
    @SerializedName("comment_count") val commentCount: Int,
    @SerializedName("created_at") val createdAt: String,
    // 展馆返回中会带上作者信息
    val username: String? = null,
    val avatar: String? = null
)

data class CreateWorkRequest(
    @SerializedName("section_id") val sectionId: Int? = null,
    val type: String, // "image" or "text"
    val title: String,
    val description: String? = null,
    val content: String? = null,
    val images: String? = null,
    val cover: String? = null
)

// ── 互动 ──

data class LikeResponse(
    @SerializedName("is_liked") val isLiked: Boolean,
    @SerializedName("like_count") val likeCount: Int
)

data class FavoriteResponse(
    @SerializedName("is_favorited") val isFavorited: Boolean,
    @SerializedName("favorite_count") val favoriteCount: Int
)

// ── 评论 ──

data class CreateCommentRequest(
    val content: String
)

data class CommentResponse(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("work_id") val workId: Int,
    val content: String,
    @SerializedName("created_at") val createdAt: String,
    val username: String,
    val avatar: String?
)

data class CommentListResponse(
    val total: Int,
    val comments: List<CommentResponse>
)

// ── 分区 ──

data class SectionResponse(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val name: String,
    val description: String?,
    val cover: String?,
    @SerializedName("sort_order") val sortOrder: Int,
    @SerializedName("created_at") val createdAt: String
)

data class CreateSectionRequest(
    val name: String,
    val description: String? = null,
    val cover: String? = null,
    @SerializedName("sort_order") val sortOrder: Int? = null
)

// ── 展馆 ──

data class GalleryResponse(
    val user: UserResponse,
    val sections: List<SectionResponse>,
    val works: List<WorkResponse>
)

// ── 看板 ──

data class StatsResponse(
    @SerializedName("work_count") val workCount: Int,
    @SerializedName("total_likes") val totalLikes: Int,
    @SerializedName("total_favorites") val totalFavorites: Int,
    @SerializedName("total_comments") val totalComments: Int,
    @SerializedName("total_views") val totalViews: Int
)

data class TrendItem(
    val date: String,
    val count: Int
)

data class TrendResponse(
    val trend: List<TrendItem>
)

data class RankingItemResponse(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val title: String,
    val type: String,
    val images: String?,
    val cover: String?,
    @SerializedName("view_count") val viewCount: Int,
    @SerializedName("like_count") val likeCount: Int,
    @SerializedName("favorite_count") val favoriteCount: Int,
    @SerializedName("comment_count") val commentCount: Int,
    val username: String?,
    val avatar: String?,
    val rank: Int
)

// ── 上传 ──

data class UploadResponse(
    val url: String,
    val filename: String
)

// ── 分页 ──

data class PaginatedWorkList(
    val total: Int,
    val works: List<WorkResponse>
)

data class PaginatedItemList(
    val total: Int,
    val items: List<WorkResponse>
)

// ── 通用 ──

data class ErrorResponse(
    val detail: String
)
