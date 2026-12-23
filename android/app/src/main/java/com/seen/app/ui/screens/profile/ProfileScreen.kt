package com.seen.app.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seen.app.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onWorkClick: (Int) -> Unit,
    onGalleryClick: (Int) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showAvatarDialog by remember { mutableStateOf(false) }

    // 头像选择器
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.uploadAvatar(it) }
    }

    // 登出确认对话框
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("退出登录") },
            text = { Text("确定要退出吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("确定", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶栏
        item {
            TopAppBar(
                title = { Text("个人中心") },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.Outlined.Logout, contentDescription = "退出")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }

        when (val s = state) {
            is ProfileUiState.Loading -> {
                item { LoadingIndicator(modifier = Modifier.height(300.dp)) }
            }
            is ProfileUiState.Error -> {
                item { ErrorView(message = s.message, onRetry = viewModel::loadProfile) }
            }
            is ProfileUiState.Success -> {
                // 用户信息卡片
                item {
                    UserInfoCard(
                        user = s.user,
                        isEditing = s.editing,
                        editBio = s.editBio,
                        isUploadingAvatar = s.isUploadingAvatar,
                        onStartEdit = viewModel::startEditing,
                        onSaveEdit = viewModel::saveProfile,
                        onCancelEdit = viewModel::cancelEditing,
                        onBioChange = viewModel::setEditBio,
                        onAvatarClick = { avatarPickerLauncher.launch("image/*") },
                        onGalleryClick = { onGalleryClick(s.user.id) }
                    )
                }

                // 作品 / 收藏 切换
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        FilterChip(
                            selected = s.showMyWorks,
                            onClick = { if (!s.showMyWorks) viewModel.toggleShowMyWorks() },
                            label = { Text("我的作品 (${s.works.size})") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Article, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        FilterChip(
                            selected = !s.showMyWorks,
                            onClick = { if (s.showMyWorks) viewModel.toggleShowMyWorks() },
                            label = { Text("我的收藏 (${s.favorites.size})") },
                            leadingIcon = {
                                Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }

                // 作品列表
                val displayWorks = if (s.showMyWorks) s.works else s.favorites
                if (displayWorks.isEmpty()) {
                    item { EmptyView(message = if (s.showMyWorks) "还没有发布作品" else "还没有收藏") }
                } else {
                    items(displayWorks, key = { it.id }) { work ->
                        WorkListItem(
                            work = work,
                            onClick = { onWorkClick(work.id) },
                            onDelete = if (s.showMyWorks) ({ viewModel.deleteWork(work.id) }) else null,
                            isDeleting = s.isDeleting == work.id
                        )
                    }

                    // 加载更多
                    val hasMore = if (s.showMyWorks) s.hasMoreWorks else s.hasMoreFavorites
                    if (hasMore) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (s.isLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    TextButton(
                                        onClick = {
                                            if (s.showMyWorks) viewModel.loadMoreWorks()
                                            else viewModel.loadMoreFavorites()
                                        }
                                    ) {
                                        Text("加载更多")
                                    }
                                }
                            }
                        }
                    }
                }

                // 分区管理
                item {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "分区管理",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::showSectionDialog) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("新建分区")
                        }
                    }
                    s.sections.forEach { section ->
                        SectionItem(
                            name = section.name,
                            description = section.description,
                            onDelete = { viewModel.deleteSection(section.id) }
                        )
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // 新建分区对话框
    if (state is ProfileUiState.Success && (state as ProfileUiState.Success).showSectionDialog) {
        AlertDialog(
            onDismissRequest = viewModel::hideSectionDialog,
            title = { Text("新建分区") },
            text = {
                OutlinedTextField(
                    value = (state as ProfileUiState.Success).newSectionName,
                    onValueChange = viewModel::setNewSectionName,
                    label = { Text("分区名称") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::createSection) {
                    Text("创建")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::hideSectionDialog) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun UserInfoCard(
    user: com.seen.app.data.model.UserResponse,
    isEditing: Boolean,
    editBio: String,
    isUploadingAvatar: Boolean = false,
    onStartEdit: () -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onBioChange: (String) -> Unit,
    onAvatarClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                AvatarImage(
                    avatarUrl = user.avatar,
                    name = user.username,
                    modifier = Modifier
                        .size(80.dp)
                        .clickable(onClick = onAvatarClick)
                )
                if (isUploadingAvatar) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "点击换头像",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onAvatarClick)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = user.username,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (isEditing) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editBio,
                    onValueChange = onBioChange,
                    label = { Text("个人简介") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onCancelEdit) { Text("取消") }
                    Button(onClick = onSaveEdit) { Text("保存") }
                }
            } else {
                if (!user.bio.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = user.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onStartEdit) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("编辑资料")
                    }
                    OutlinedButton(onClick = onGalleryClick) {
                        Icon(Icons.Outlined.AccountBox, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("我的展馆")
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkListItem(
    work: com.seen.app.data.model.WorkResponse,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
    isDeleting: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = work.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${work.createdAt.take(10)} · ${work.viewCount}次浏览",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onDelete != null) {
                if (isDeleting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "删除",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionItem(
    name: String,
    description: String?,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleSmall)
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "删除分区",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
