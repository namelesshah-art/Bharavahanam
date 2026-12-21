package com.example.ui.screens

import android.app.Activity
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachOrange
import com.example.ui.theme.PeachOrangeDeep
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.SoftCoralDeep
import com.example.ui.theme.SoftCreamVariant
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.util.IntentHelpers
import com.example.ui.viewmodel.AiChatMessage
import com.example.ui.viewmodel.AiChatStatus

@Composable
fun AiSaathiScreen(
    messages: List<AiChatMessage>,
    status: AiChatStatus,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryLast: () -> Unit,
    onOpenBooking: () -> Unit
) {
    BackHandler(onBack = onBack)

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val heard = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!heard.isNullOrBlank()) {
                onSendMessage(heard)
            }
        }
    }

    LaunchedEffect(messages.size, status) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "1 BHK ke liye kaunsi gaadi?",
        "Barish mein sofa kaise bachaye?",
        "Rate kaise calculate hota hai?",
        "Bike bhejne ke safe tips?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            // Top Bar
            Surface(
                color = WarmWhite,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Peeche jao",
                            tint = SoftDarkGrey
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = PeachContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "AI Saathi",
                                tint = PeachOrangeDeep,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bharavahanam AI Saathi",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SoftDarkGrey,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "Hindi & English mein kuch bhi pucho",
                            style = MaterialTheme.typography.bodySmall.copy(color = MintGreenDeep)
                        )
                    }
                    TextButton(
                        onClick = onOpenBooking,
                        modifier = Modifier.testTag("ai_book_shortcut")
                    ) {
                        Text(
                            text = "Book",
                            color = PeachOrangeDeep,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(message = msg)
                }

                if (status is AiChatStatus.Loading) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmWhite,
                            border = BorderStroke(1.dp, WarmOutline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = PeachOrangeDeep
                                )
                                Text(
                                    text = "Soch raha hoon...",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SoftMutedGrey)
                                )
                            }
                        }
                    }
                }

                if (status is AiChatStatus.Error) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SoftCoralContainer,
                            border = BorderStroke(1.dp, SoftCoral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = SoftCoralDeep
                                )
                                Text(
                                    text = status.message,
                                    style = MaterialTheme.typography.bodySmall.copy(color = SoftCoralDeep),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onRetryLast,
                                    modifier = Modifier.testTag("ai_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Dubara koshish karo",
                                        tint = SoftCoralDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Suggestion Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { prompt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SkyContainer,
                        border = BorderStroke(1.dp, WarmOutline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = status !is AiChatStatus.Loading && status !is AiChatStatus.Streaming) {
                                onSendMessage(prompt)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SkyBlueDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Input Row
            Surface(
                color = WarmWhite,
                border = BorderStroke(1.dp, WarmOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            try {
                                speechLauncher.launch(IntentHelpers.buildSpeechIntent("AI Saathi se kya puchna hai?"))
                            } catch (_: Exception) {
                                // Speech service unavailable on this device
                            }
                        },
                        modifier = Modifier.testTag("ai_mic_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MintContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Bol kar pucho",
                                    tint = MintGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Apna sawaal likho...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PeachOrange,
                            unfocusedBorderColor = WarmOutline,
                            focusedContainerColor = CreamBackground,
                            unfocusedContainerColor = CreamBackground
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input")
                    )

                    val canSend = inputText.isNotBlank() &&
                        status !is AiChatStatus.Loading &&
                        status !is AiChatStatus.Streaming
                    IconButton(
                        enabled = canSend,
                        onClick = {
                            val text = inputText.trim()
                            inputText = ""
                            onSendMessage(text)
                        },
                        modifier = Modifier.testTag("ai_send_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (canSend) PeachOrange else SoftCreamVariant,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Bhejo",
                                    tint = if (canSend) SoftDarkGrey else SoftMutedGrey,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: AiChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isUser) 20.dp else 6.dp,
                bottomEnd = if (message.isUser) 6.dp else 20.dp
            ),
            color = if (message.isUser) PeachContainer else WarmWhite,
            border = BorderStroke(1.dp, if (message.isUser) PeachOrange.copy(alpha = 0.6f) else WarmOutline),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!message.isUser) {
                    Text(
                        text = "AI Saathi",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PeachOrangeDeep,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SoftDarkGrey,
                        lineHeight = 21.sp,
                        fontSize = 15.sp
                    )
                )
            }
        }
    }
}
