package com.seen.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seen.app.ui.components.EmptyView
import com.seen.app.ui.components.ErrorView
import com.seen.app.ui.components.LoadingIndicator
import com.seen.app.ui.components.WorkCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onWorkClick: (Int) -> Unit,
    onGalleryClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶栏
        TopAppBar(
            title = {
                Text(
                    text = "Seen",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        when (val s = state) {
            is HomeUiState.Loading -> LoadingIndicator()
            is HomeUiState.Error -> ErrorView(
                message = s.message,
                onRetry = viewModel::loadHotWorks
            )
            is HomeUiState.Success -> {
                if (s.works.isEmpty()) {
                    EmptyView(message = "还没有作品")
                } else {
                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = viewModel::refresh
                    ) {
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
