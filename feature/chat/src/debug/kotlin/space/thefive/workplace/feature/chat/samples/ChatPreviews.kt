package space.thefive.workplace.feature.chat.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import space.thefive.workplace.core.design.WorkplaceTheme
import space.thefive.workplace.core.shell.PageState
import space.thefive.workplace.feature.chat.ChatPage
import space.thefive.workplace.feature.chat.ConversationPage
import space.thefive.workplace.feature.chat.RepliesPage

@Preview(name = "Chats")
@Composable
private fun ChatsPreview() = WorkplaceTheme { ChatPage(PageState.Ready(chatsSample()), onAction = {}) }

@Preview(name = "First day")
@Composable
private fun FirstDayPreview() = WorkplaceTheme { ChatPage(PageState.Ready(emptyChatsSample()), onAction = {}) }

@Preview(name = "A channel", heightDp = 1400)
@Composable
private fun ChannelPreview() = WorkplaceTheme { ConversationPage(PageState.Ready(channelChatSample()), onAction = {}) }

@Preview(name = "One person")
@Composable
private fun DirectPreview() = WorkplaceTheme { ConversationPage(PageState.Ready(directChatSample()), onAction = {}) }

@Preview(name = "Thread")
@Composable
private fun ThreadPreview() = WorkplaceTheme { RepliesPage(PageState.Ready(repliesSample()), onAction = {}) }
