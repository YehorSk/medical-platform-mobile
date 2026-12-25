package com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Conversation
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list.components.ConversationItem
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list.viewmodel.ChatListAction
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list.viewmodel.ChatListState
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list.viewmodel.ChatListViewModel
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.chat
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import medicalplatformmobile.shared.generated.resources.chat_no_conversations

@Composable
fun ChatListScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatListViewModel = koinViewModel(),
    selectedChatId: String? = null,
    onConversationClick: (Conversation) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ChatListScreenRoot(
        modifier = modifier,
        state = state,
        selectedChatId = selectedChatId,
        onAction = { action ->
            when (action) {
                is ChatListAction.OnConversationClick -> onConversationClick(action.conversation)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun ChatListScreenRoot(
    modifier: Modifier = Modifier,
    state: ChatListState,
    selectedChatId: String? = null,
    onAction: (ChatListAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.chat),
            onGoBackClicked = {}
        )
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading || state.authData == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.conversations.isEmpty() -> {
                    Text(
                        text = stringResource(UiRes.string.chat_no_conversations),
                        color = Color(0xFF717182),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = state.conversations,
                            key = { it.id }
                        ) { conversation ->
                            ConversationItem(
                                conversation = conversation,
                                localUser = state.authData,
                                isSelected = conversation.id == selectedChatId,
                                onClick = { onAction(ChatListAction.OnConversationClick(conversation)) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}