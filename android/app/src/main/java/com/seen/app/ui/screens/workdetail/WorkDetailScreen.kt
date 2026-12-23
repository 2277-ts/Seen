package com.seen.app.ui.screens.workdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.seen.app.data.api.ServerConfig
import com.seen.app.data.model.CommentResponse
import com.seen.app.ui.components.AvatarImage
import com.seen.app.ui.components.ErrorView
import com.seen.app.ui.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkDetailScreen(
    workId: Int,
    onBack: () -> Unit,
    onGalleryClick: (Int) -> Unit,
    viewModel: WorkDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(workId) {
        viewModel.load(workId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when (val s = state) {
            is WorkDetailUiState.Loading -> LoadingIndicator(modifier = Modifier.padding(padding))
            is WorkDetailUiState.Error -> ErrorView(
                message = s.message,
                onRetry = { viewModel.load(workId) },
                modifier = Modifier.padding(padding)
            )
            is WorkDetailUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // 图片展示
                    if (s.work.type == "image") {
                        val imageUrl = s.work.cover
                            ?: s.work.images?.split(",")?.firstOrNull()
                        if (!imageUrl.isNullOrBlank()) {
                            item {
                                val fullUrl = if (imageUrl.startsWith("http")) imageUrl
                                    else "${ServerConfig.BASE_URL.trimEnd('/')}$imageUrl"
                                AsyncImage(
                                    model = fullUrl,
                                    contentDescription = s.work.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 400.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }

                    // 标题
                    item {
                        Text(
                            text = s.work.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    // 作者信息
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onGalleryClick(s.work.userId) }
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarImage(
                                avatarUrl = s.work.avatar,
                                name = s.work.username,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = s.work.username ?: "用户${s.work.userId}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = s.work.createdAt.take(10),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 描述
                    if (!s.work.description.isNullOrBlank()) {
                        item {
                            Text(
                                text = s.work.description,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // 文字内容
                    if (s.work.type == "text" && !s.work.content.isNullOrBlank()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Text(
                                    text = s.work.content,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }

                    // 互动按钮栏
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            InteractionButton(
                                icon = if (s.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                text = formatCount(s.work.likeCount),
                                isActive = s.isLiked,
                                activeColor = MaterialTheme.colorScheme.error,
                                onClick = { viewModel.toggleLike(workId) }
                            )
                            InteractionButton(
                                icon = if (s.isFavorited) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                text = formatCount(s.work.favoriteCount),
                                isActive = s.isFavorited,
                                activeColor = MaterialTheme.colorScheme.primary,
                                onClick = { viewModel.toggleFavorite(workId) }
                            )
                            InteractionButton(
                                icon = Icons.Outlined.ChatBubbleOutline,
                                text = formatCount(s.work.commentCount),
                                isActive = false,
                                activeColor = MaterialTheme.colorScheme.primary,
                                onClick = { }
                            )
                            InteractionButton(
                                icon = Icons.Outlined.Visibility,
                                text = formatCount(s.work.viewCount),
                                isActive = false,
                                activeColor = MaterialTheme.colorScheme.primary,
                                onClick = { }
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }

                    // 评论标题
                    item {
                        Text(
                            text = "评论 (${s.work.commentCount})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }

                    // 评论输入
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = s.commentText,
                                onValueChange = viewModel::setCommentText,
                                placeholder = { Text("写下你的评论...") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors()
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = { viewModel.submitComment(workId) },
                                enabled = s.commentText.isNotBlank() && !s.isSubmittingComment
                            ) {
                                if (s.isSubmittingComment) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        Icons.Filled.Send,
                                        contentDescription = "发送",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // 评论列表
                    items(s.comments, key = { it.id }) { comment ->
                        CommentItem(
                            comment = comment,
                            onDelete = { viewModel.deleteComment(workId, comment.id) }
                        )
                    }

                    // 底部留白
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun InteractionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    isActive: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CommentItem(
    comment: CommentResponse,
    onDelete: () -> Unit
) {
    var showDelete by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        AvatarImage(
            avatarUrl = comment.avatar,
            name = comment.username,
            modifier = Modifier.size(32.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.username,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = comment.createdAt.take(10),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        // 长按删除功能简化处理，用图标按钮
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                Icons.Outlined.Close,
                contentDescription = "删除",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatCount(count: Int): String = when {
    count >= 10000 -> "${count / 10000}w"
    count >= 1000 -> "${count / 1000}k"
    else -> count.toString()
}
