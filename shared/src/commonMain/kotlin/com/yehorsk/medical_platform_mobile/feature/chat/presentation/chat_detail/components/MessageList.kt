package com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultPagingFooter
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list.model.MessageUi
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.no_messages
import medicalplatformmobile.shared.generated.resources.no_messages_subtitle
import org.jetbrains.compose.resources.stringResource

@Composable
fun MessageList(
    messages: List<MessageUi>,
    isLoading: Boolean,
    listState: LazyListState,
    onMessageRetryClick: (MessageUi.LocalUserMessage) -> Unit,
    modifier: Modifier = Modifier,
    onMessageDiscardClick: (MessageUi.LocalUserMessage) -> Unit = {},
    hasOlder: Boolean = false,
    olderLoadState: LoadState = LoadState.NotLoading(false),
    onLoadOlder: () -> Unit = {}
) {
    if(messages.isEmpty() && !isLoading) {
        Box(
            modifier = modifier
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptySection(
                title = stringResource(UiRes.string.no_messages),
                description = stringResource(UiRes.string.no_messages_subtitle),
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            state = listState,
            contentPadding = PaddingValues(16.dp),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = messages,
                key = { it.id }
            ) { message ->
                MedConnectMessageListItem(
                    messageUi = message,
                    onRetryClick = onMessageRetryClick,
                    onDiscardClick = onMessageDiscardClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when {
                isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                hasOlder -> {
                    item {
                        LaunchedEffect(olderLoadState, messages.size) {
                            when (olderLoadState) {
                                is LoadState.NotLoading -> onLoadOlder()
                                is LoadState.Error -> listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
                                is LoadState.Loading -> Unit
                            }
                        }
                        DefaultPagingFooter(
                            loadState = if (olderLoadState is LoadState.Error) olderLoadState else LoadState.Loading,
                            onRetry = onLoadOlder
                        )
                    }
                }
            }
        }
    }
}
