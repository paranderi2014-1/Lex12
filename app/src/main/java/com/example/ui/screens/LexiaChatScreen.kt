package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.legal.LexiaChatEngine
import com.example.data.model.LexiaChatMessage
import com.example.data.model.MessageSender
import com.example.data.model.VerificationLink
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavyDeepBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexiaChatScreen(
    uiState: LexUiState,
    viewModel: LexViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.chatMessages.size, uiState.isChatThinking) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeepBackground)
    ) {
        // Chat Header en Azul Marino y Plata Cromada
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = NavyDarkSurface,
                titleContentColor = ChromeSilverBright,
                navigationIconContentColor = ChromeSilverBright,
                actionIconContentColor = ChromeSilverBright
            ),
            navigationIcon = {
                IconButton(onClick = onBackClick, modifier = Modifier.testTag("btn_back_from_chat")) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            title = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "LexiaChat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = ChromeSilverBright
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = NavyPrimary,
                            modifier = Modifier.border(0.5.dp, ChromeBorderBright, RoundedCornerShape(4.dp))
                        ) {
                            Text(
                                text = "SDK GEMINI",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChromeSilverBright,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "Grounding legal verificado con BACN y CSJ",
                        fontSize = 10.sp,
                        color = ChromeSilverMuted
                    )
                }
            },
            actions = {
                IconButton(onClick = { viewModel.clearChat() }) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Limpiar Conversación",
                        tint = ChromeSilverMuted
                    )
                }
            }
        )

        // Web Verification Live Sources Pill
        Surface(
            color = NavySurfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, ChromeBorder, RoundedCornerShape(0.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = ChromeBlueAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Fuentes Prioritarias de Leyes Paraguayas:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChromeSilverSatin
                    )
                }
                Text(
                    text = "BACN • CSJ • PJ",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChromeSilverBright
                )
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.chatMessages, key = { it.id }) { message ->
                ChatMessageItem(
                    message = message,
                    onLinkClick = { url ->
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }
                )
            }

            if (uiState.isChatThinking) {
                item {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = ChromeSilverBright,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LexiaChat analizando legislación con Gemini SDK...",
                            fontSize = 11.sp,
                            color = ChromeSilverMuted
                        )
                    }
                }
            }
        }

        // Suggested Prompts Chips
        val promptScrollState = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(promptScrollState)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LexiaChatEngine.defaultSuggestedPrompts.forEach { prompt ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NavySurfaceContainer,
                    modifier = Modifier
                        .border(1.dp, ChromeBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.sendChatMessage(prompt) }
                ) {
                    Text(
                        text = prompt,
                        fontSize = 11.sp,
                        color = ChromeSilverSatin,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Input Field and Send Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.chatInput,
                onValueChange = { viewModel.updateChatInput(it) },
                placeholder = { Text("Consulta legal paraguaya con Gemini...", color = ChromeSilverMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ChromeSilverBright,
                    unfocusedBorderColor = ChromeBorder,
                    focusedTextColor = ChromeSilverBright,
                    unfocusedTextColor = ChromeSilverBright,
                    focusedContainerColor = NavyDarkSurface,
                    unfocusedContainerColor = NavyDarkSurface
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_chat_query"),
                shape = RoundedCornerShape(24.dp),
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { viewModel.sendChatMessage() },
                enabled = uiState.chatInput.isNotBlank() && !uiState.isChatThinking,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (uiState.chatInput.isNotBlank()) NavyPrimary
                        else NavySurfaceContainer
                    )
                    .border(
                        1.dp,
                        if (uiState.chatInput.isNotBlank()) ChromeSilverBright else ChromeBorder,
                        CircleShape
                    )
                    .testTag("btn_send_chat")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    tint = if (uiState.chatInput.isNotBlank()) ChromeSilverBright else ChromeSilverMuted
                )
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    message: LexiaChatMessage,
    onLinkClick: (String) -> Unit
) {
    val isUser = message.sender == MessageSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            if (!isUser) {
                Surface(
                    shape = CircleShape,
                    color = NavyPrimary,
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, ChromeSilverSatin, CircleShape)
                        .padding(bottom = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "LexiaChat",
                        tint = ChromeSilverBright,
                        modifier = Modifier.padding(6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) NavyPrimary else NavyCard
                ),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                modifier = Modifier.border(
                    width = 1.dp,
                    color = if (isUser) ChromeBorderBright else ChromeBorder,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = message.text,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = ChromeSilverBright
                    )

                    message.legalCitation?.let { citation ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NavySurfaceContainer,
                            modifier = Modifier.border(0.5.dp, ChromeBorder, RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = "Fundamentación: $citation",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ChromeSilverSatin,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (message.verificationLinks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Verificación en portales oficiales:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChromeSilverMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            message.verificationLinks.forEach { link ->
                                AssistChip(
                                    onClick = { onLinkClick(link.url) },
                                    label = { Text(link.title, fontSize = 10.sp, color = ChromeSilverBright) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.OpenInBrowser,
                                            contentDescription = null,
                                            tint = ChromeSilverBright,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = NavySurfaceContainer,
                                        labelColor = ChromeSilverBright
                                    ),
                                    border = AssistChipDefaults.assistChipBorder(
                                        enabled = true,
                                        borderColor = ChromeBorderBright
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
