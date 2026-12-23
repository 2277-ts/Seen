package com.seen.app.ui.screens.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
fun GalleryScreen(
    userId: Int,
    onBack: () -> Unit,
    onWorkClick: (Int) -> Unit,
    viewModel: GalleryViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.load(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("展馆") },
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
            is GalleryUiState.Loading -> LoadingIndicator(modifier = Modifier.padding(padding))
            is GalleryUiState.Error -> ErrorView(
                message = s.message,
                onRetry = { viewModel.load(userId) },
                modifier = Modifier.padding(padding)
            )
            is GalleryUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // 用户信息
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AvatarImage(
                                avatarUrl = s.user.avatar,
                                name = s.user.username,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = s.user.username,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (!s.user.bio.isNullOrBlank()) {
                                Text(
                                    text = s.user.bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "共 ${s.works.size} 个作品",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // 分区筛选
                    if (s.sections.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = s.selectedSectionId == null,
                                onClick = { viewModel.filterBySection(userId, null) },
                                label = { Text("全部") }
                            )
                            s.sections.forEach { section ->
                                FilterChip(
                                    selected = s.selectedSectionId == section.id,
                                    onClick = { viewModel.filterBySection(userId, section.id) },
                                    label = { Text(section.name) }
                                )
                            }
                        }
                    }

                    // 作品列表
                    if (s.works.isEmpty()) {
                        EmptyView(message = "暂无作品")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(s.works, key = { it.id }) { work ->
                                WorkCard(
                                    work = work,
                                    onClick = { onWorkClick(work.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
