package com.example.lawguard.ui.screens.qa

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import com.example.lawguard.ui.theme.SceneIntern
import com.example.lawguard.ui.theme.SceneInternBg
import com.example.lawguard.ui.theme.SceneParttime
import com.example.lawguard.ui.theme.SceneParttimeBg
import com.example.lawguard.ui.theme.SceneRent
import com.example.lawguard.ui.theme.SceneRentBg

data class Message(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalQAScreen(
    sceneId: String = "",
    initialQuestion: String = "",
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: LegalQAViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val (title, subtitle, accentColor) = when (sceneId) {
        "rent" -> Triple("租房纠纷", "租房合同、押金、退租等问题", SceneRent)
        "parttime" -> Triple("兼职维权", "工资、工时、权益保障", SceneParttime)
        "intern" -> Triple("实习权益", "实习期权益、知识产权", SceneIntern)
        else -> Triple("法律问答", "专业法律咨询", SceneRent)
    }

    var inputText by remember(initialQuestion) { mutableStateOf(initialQuestion) }
    val listState = rememberLazyListState()

    // Welcome message with personality
    val welcomeMessage = when (sceneId) {
        "rent" -> "👋 你好！我是法守护的租房法律助手。\n\n针对「$subtitle」场景，帮你分析合同陷阱、押金纠纷、房东责任等常见问题。\n\n遇到任何租房烦恼，都可以问我哦！"
        "parttime" -> "💪 你好！我是法守护的兼职维权助手。\n\n拖欠工资、工时纠纷、老板跑路...这些问题我都帮你分析得清清楚楚。\n\n你的权益，我来守护！"
        "intern" -> "📚 你好！我是法守护的实习权益顾问。\n\n实习期被当免费劳动力？协议条款看不懂？我来帮你拨开迷雾。\n\n一起维护你的正当权益！"
        else -> "👋 你好！我是法守护的法律AI助手。\n\n针对「$subtitle」场景，我可以帮你：\n• 分析具体法律问题\n• 提供维权建议\n• 引用相关法条案例\n\n请描述你的问题："
    }

    // Initialize welcome message when scene changes
    LaunchedEffect(sceneId) {
        viewModel.initializeWithWelcomeMessage(welcomeMessage)
    }

    // Scroll to bottom when messages change
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "返回首页",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
        ) {
            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.messages) { message ->
                    MessageBubble(
                        message = message,
                        accentColor = accentColor
                    )
                }
            }

            // Quick Suggestions (when no messages or empty input)
            if (uiState.messages.size <= 1) {
                QuickSuggestions(
                    sceneId = sceneId,
                    accentColor = accentColor,
                    onSuggestionClick = { suggestion ->
                        inputText = suggestion
                    }
                )
            }

            // Input Area
            ChatInputArea(
                value = inputText,
                onValueChange = { inputText = it },
                onSend = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(inputText)
                        inputText = ""
                    }
                },
                isLoading = uiState.isLoading,
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun MessageBubble(
    message: Message,
    accentColor: Color
) {
    val isUser = message.isUser
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(message.id) {
        isVisible = true
    }

    // Animation for bubble entrance
    val offsetX by animateFloatAsState(
        targetValue = if (isVisible) 0f else if (isUser) 30f else (-30f),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "offsetX"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(300),
        label = "alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.8f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "scale"
    )

    // Get scene-specific background colors for AI messages
    val aiBubbleBg = when (accentColor) {
        SceneRent -> SceneRentBg
        SceneParttime -> SceneParttimeBg
        SceneIntern -> SceneInternBg
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetX.roundToInt(), 0) }
            .alpha(alpha)
            .scale(scale),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // AI Avatar with gradient
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.75f))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 18.dp
            ),
            color = if (isUser) {
                accentColor
            } else {
                aiBubbleBg
            },
            shadowElevation = if (!isUser) 2.dp else 0.dp,
            border = if (!isUser) {
                androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.15f))
            } else null
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "法守护 AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            // User Avatar with gradient
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "我",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickSuggestions(
    sceneId: String,
    accentColor: Color,
    onSuggestionClick: (String) -> Unit
) {
    val suggestions = when (sceneId) {
        "rent" -> listOf(
            "🏠 房东不退押金怎么办？",
            "📝 租房合同要注意什么？",
            "🔄 转租需要房东同意吗？"
        )
        "parttime" -> listOf(
            "💰 拖欠工资怎么维权？",
            "🏥 兼职受伤算工伤吗？",
            "🤝 口头约定的工资算数吗？"
        )
        "intern" -> listOf(
            "💵 实习期可以不给工资吗？",
            "📄 实习协议和劳动合同区别？",
            "🚪 实习期间离职要提前多久？"
        )
        else -> listOf(
            "❓ 我可以咨询哪些法律问题？",
            "📋 如何保留有效证据？",
            "⚖️ 什么时候需要找律师？"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "试试这样问",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.take(2).forEach { suggestion ->
                SuggestionChip(
                    text = suggestion,
                    accentColor = accentColor,
                    onClick = { onSuggestionClick(suggestion) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (suggestions.size > 2) {
            Spacer(modifier = Modifier.height(8.dp))
            SuggestionChip(
                text = suggestions[2],
                accentColor = accentColor,
                onClick = { onSuggestionClick(suggestions[2]) },
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
    }
}

@Composable
private fun SuggestionChip(
    text: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "chipScale"
    )

    Surface(
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = if (isPressed) 0.2f else 0.1f),
        onClick = {
            isPressed = true
            onClick()
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(100)
            isPressed = false
        }
    }
}

@Composable
private fun ChatInputArea(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean,
    accentColor: Color
) {
    val buttonScale by animateFloatAsState(
        targetValue = if (value.isNotBlank() && !isLoading) 1f else 0.9f,
        animationSpec = tween(150),
        label = "buttonScale"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                enabled = !isLoading,
                placeholder = {
                    Text(
                        "输入你的法律问题...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(24.dp),
                singleLine = false,
                maxLines = 4
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Send Button with scale animation / loading indicator
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .scale(buttonScale)
                    .background(
                        color = if (value.isNotBlank() && !isLoading) accentColor else accentColor.copy(alpha = 0.3f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(onClick = onSend) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "发送",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
