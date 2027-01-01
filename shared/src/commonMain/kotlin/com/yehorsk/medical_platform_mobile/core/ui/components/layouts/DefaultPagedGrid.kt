package com.yehorsk.medical_platform_mobile.core.ui.components.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultPagingFooter
import com.yehorsk.medical_platform_mobile.core.util.toUiText

@Composable
fun <T : Any> DefaultPagedGrid(
    items: LazyPagingItems<T>,
    itemId: (T) -> Any,
    emptyText: String,
    modifier: Modifier = Modifier,
    columns: Int = 1,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    spacing: Dp = 10.dp,
    header: (@Composable () -> Unit)? = null,
    itemContent: @Composable (T) -> Unit
) {
    val refreshState = items.loadState.refresh
    val gridState = rememberLazyGridState()

    LaunchedEffect(items) {
        var wasLoading = false
        snapshotFlow { items.loadState.refresh is LoadState.Loading }.collect { isLoading ->
            if (wasLoading && !isLoading) gridState.scrollToItem(0)
            wasLoading = isLoading
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            refreshState is LoadState.Error -> DefaultErrorState(
                text = refreshState.error.toUiText().asString(),
                onRetry = items::retry
            )

            refreshState is LoadState.NotLoading && items.itemCount == 0 -> DefaultEmptyState(emptyText)

            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                state = gridState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(spacing),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                if (header != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) { header() }
                }
                items(
                    count = items.itemCount,
                    key = items.itemKey(itemId)
                ) { index ->
                    items[index]?.let { itemContent(it) }
                }
                if (items.loadState.append !is LoadState.NotLoading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DefaultPagingFooter(
                            loadState = items.loadState.append,
                            onRetry = items::retry
                        )
                    }
                }
            }
        }
        if (refreshState is LoadState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
