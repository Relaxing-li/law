package com.example.lawguard.ui.screens.contract

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lawguard.ui.theme.RiskHigh
import com.example.lawguard.ui.theme.RiskHighBg
import com.example.lawguard.ui.theme.RiskLow
import com.example.lawguard.ui.theme.RiskLowBg
import com.example.lawguard.ui.theme.RiskMedium
import com.example.lawguard.ui.theme.RiskMediumBg
import com.example.lawguard.ui.theme.SceneRent
import kotlinx.coroutines.delay

data class RiskItem(
    val id: Int,
    val title: String,
    val description: String,
    val clause: String,
    val level: RiskLevel,
    val suggestion: String
)

enum class RiskLevel { HIGH, MEDIUM, LOW }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractResultScreen(
    contractType: String,
    imagePath: String,
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    sharedViewModel: ContractReviewViewModel? = null
) {
    val localViewModel: ContractReviewViewModel = sharedViewModel ?: hiltViewModel()
    val uiState by localViewModel.uiState.collectAsState()
    var isVisible by remember { mutableStateOf(false) }

    val scenario = remember(contractType) {
        when (contractType.lowercase()) {
            "rent" -> com.example.lawguard.domain.model.ContractScenario.RENT
            "parttime" -> com.example.lawguard.domain.model.ContractScenario.PART_TIME
            "intern" -> com.example.lawguard.domain.model.ContractScenario.INTERNSHIP
            else -> com.example.lawguard.domain.model.ContractScenario.RENT
        }
    }

    LaunchedEffect(imagePath, scenario) {
        val decodedPath = Uri.decode(imagePath)
        if (decodedPath.isNotBlank() && decodedPath != "uploaded") {
            val file = java.io.File(decodedPath)
            if (file.exists()) {
                val bytes = file.readBytes()
                val base64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                localViewModel.processImage(base64, scenario)
            } else {
                localViewModel.setError("未找到合同图片，请重新拍摄后再试")
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    val riskItems = remember(uiState.analysisResult) {
        uiState.analysisResult?.riskClauses?.mapIndexed { index, clause ->
            RiskItem(
                id = clause.originalIndex,
                title = clause.category,
                description = clause.riskLevel.name,
                clause = clause.clauseText,
                level = when (clause.riskLevel) {
                    com.example.lawguard.domain.model.RiskLevel.HIGH -> RiskLevel.HIGH
                    com.example.lawguard.domain.model.RiskLevel.MEDIUM -> RiskLevel.MEDIUM
                    com.example.lawguard.domain.model.RiskLevel.LOW -> RiskLevel.LOW
                },
                suggestion = clause.suggestion
            )
        } ?: emptyList()
    }

    val highCount = riskItems.count { it.level == RiskLevel.HIGH }
    val mediumCount = riskItems.count { it.level == RiskLevel.MEDIUM }
    val lowCount = riskItems.count { it.level == RiskLevel.LOW }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "审查结果",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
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
                        Icon(Icons.Default.Home, contentDescription = "首页", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                // Loading / Processing state
                uiState.isProcessing -> {
                    ProcessingContent(
                        step = uiState.processingStep ?: "正在处理...",
                        streamingContent = uiState.streamingContent,
                        isStreaming = uiState.isStreaming,
                        analysisSteps = uiState.analysisSteps,
                        isVisible = isVisible
                    )
                }

                // Error state
                uiState.error != null -> {
                    ErrorContent(
                        error = uiState.error!!,
                        isVisible = isVisible,
                        onBack = onBack
                    )
                }

                // Has result
                uiState.analysisResult != null -> {
                    val totalRiskCount = highCount + mediumCount + lowCount
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            RiskSummaryCard(
                                highCount = highCount,
                                mediumCount = mediumCount,
                                lowCount = lowCount,
                                isVisible = isVisible
                            )
                        }

                        item {
                            OverallAssessment(
                                riskCount = totalRiskCount,
                                isVisible = isVisible
                            )
                        }

                        if (riskItems.isEmpty()) {
                            item {
                                NoRiskContent(isVisible = isVisible)
                            }
                        } else {
                            itemsIndexed(riskItems) { index, item ->
                                RiskItemCard(
                                    item = item,
                                    isVisible = isVisible,
                                    delayMs = 300L + (index * 100L)
                                )
                            }
                        }

                    }
                }

                else -> {
                    EmptyContent(isVisible = isVisible, onBack = onBack)
                }
            }
        }
    }
}

@Composable
private fun ProcessingContent(
    step: String,
    streamingContent: String,
    isStreaming: Boolean,
    analysisSteps: List<String>,
    isVisible: Boolean
) {
    var displayText by remember(streamingContent) { mutableStateOf("") }

    LaunchedEffect(streamingContent) {
        displayText = streamingContent
    }

    // Determine current step index
    val currentStepIndex = when {
        step.contains("上传") -> 0
        step.contains("分析") -> 1
        else -> 1
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(500))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Hero 文字
            Text(
                text = "AI 合同审查",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (currentStepIndex) {
                    0 -> "正在上传合同图片..."
                    else -> "正在分析合同风险..."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 步骤进度指示器
            StepProgressIndicator(
                currentStep = currentStepIndex,
                totalSteps = 3
            )

            Spacer(modifier = Modifier.height(48.dp))

            // AI 思考内容卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = SceneRent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = SceneRent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isStreaming) "AI 正在分析中..." else "准备中...",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SceneRent
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = when {
                            displayText.isNotBlank() -> displayText
                            currentStepIndex == 0 -> "正在将合同图片上传至云端，请稍候..."
                            else -> "正在识别合同条款并分析风险..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 6,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 工具调用步骤（如果 AI 调用了工具）
            if (analysisSteps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "工具调用",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        analysisSteps.take(3).forEach { toolStep ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = RiskLow,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = toolStep,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "请勿关闭应用",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

@Composable
private fun StepProgressIndicator(
    currentStep: Int,
    totalSteps: Int
) {
    val steps = listOf("上传图片", "AI 分析", "生成报告")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, stepName ->
            val state = when {
                index < currentStep -> StepState.COMPLETED
                index == currentStep -> StepState.CURRENT
                else -> StepState.PENDING
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                // 步骤圆圈
                StepCircle(
                    stepNumber = index + 1,
                    state = state
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 步骤文字
                Text(
                    text = stepName,
                    style = MaterialTheme.typography.labelMedium,
                    color = when (state) {
                        StepState.COMPLETED -> SceneRent
                        StepState.CURRENT -> MaterialTheme.colorScheme.onBackground
                        StepState.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                    fontWeight = if (state == StepState.CURRENT) FontWeight.Bold else FontWeight.Normal
                )
            }

            // 步骤间连接线（除了最后一个）
            if (index < totalSteps - 1) {
                val lineColor = if (index < currentStep) SceneRent else MaterialTheme.colorScheme.outlineVariant
                Box(
                    modifier = Modifier
                        .weight(0.8f)
                        .height(2.dp)
                        .padding(horizontal = 4.dp)
                        .background(lineColor, RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

private enum class StepState { COMPLETED, CURRENT, PENDING }

@Composable
private fun StepCircle(
    stepNumber: Int,
    state: StepState
) {
    val infiniteTransition = rememberInfiniteTransition(label = "step$stepNumber")

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .then(
                if (state == StepState.CURRENT) Modifier.scale(scale) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // 外圈（current 状态有 pulse 效果）
        if (state == StepState.CURRENT) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = SceneRent.copy(alpha = pulseAlpha * 0.3f),
                        shape = CircleShape
                    )
            )
        }

        // 主体圆圈
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = when (state) {
                        StepState.COMPLETED -> SceneRent
                        StepState.CURRENT -> SceneRent.copy(alpha = 0.15f)
                        StepState.PENDING -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = CircleShape
                )
                .then(
                    if (state == StepState.CURRENT) Modifier
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(SceneRent, SceneRent.copy(alpha = 0.8f))
                            ),
                            shape = CircleShape
                        )
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                StepState.COMPLETED -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "已完成",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                StepState.CURRENT -> {
                    if (state == StepState.CURRENT) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                    }
                }
                StepState.PENDING -> {
                    Text(
                        text = stepNumber.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    isVisible: Boolean,
    onBack: () -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        color = RiskHighBg,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = RiskHigh,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "处理失败",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onBack,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SceneRent
                )
            ) {
                Text(
                    text = "返回重试",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyContent(
    isVisible: Boolean,
    onBack: () -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(500))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "暂无审查结果",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "请先拍摄合同照片进行分析",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onBack,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SceneRent
                )
            ) {
                Text(
                    text = "返回拍摄",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun NoRiskContent(isVisible: Boolean) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = RiskLowBg
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = RiskLow,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "审查已完成，未发现明显风险条款。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun RiskSummaryCard(
    highCount: Int,
    mediumCount: Int,
    lowCount: Int,
    isVisible: Boolean
) {
    val overallRisk = when {
        highCount > 0 -> RiskLevel.HIGH
        mediumCount > 0 -> RiskLevel.MEDIUM
        else -> RiskLevel.LOW
    }

    val backgroundColor: Color
    val iconColor: Color
    val icon: ImageVector
    val title: String

    when (overallRisk) {
        RiskLevel.HIGH -> {
            backgroundColor = RiskHighBg
            iconColor = RiskHigh
            icon = Icons.Default.Close
            title = "高风险合同"
        }
        RiskLevel.MEDIUM -> {
            backgroundColor = RiskMediumBg
            iconColor = RiskMedium
            icon = Icons.Default.Warning
            title = "中风险合同"
        }
        RiskLevel.LOW -> {
            backgroundColor = RiskLowBg
            iconColor = RiskLow
            icon = Icons.Default.Check
            title = "低风险合同"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = iconColor.copy(alpha = 0.3f)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    iconColor,
                                    iconColor.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(
                                        color = Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "发现 ${highCount + mediumCount + lowCount} 个风险点",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RiskStat(
                        count = highCount,
                        label = "高风险",
                        color = RiskHigh
                    )
                    RiskStat(
                        count = mediumCount,
                        label = "中风险",
                        color = RiskMedium
                    )
                    RiskStat(
                        count = lowCount,
                        label = "低风险",
                        color = RiskLow
                    )
                }
            }
        }
    }
}

@Composable
private fun RiskStat(
    count: Int,
    label: String,
    color: Color
) {
    val animatedCount by animateIntAsState(
        targetValue = count,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "count"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (count > 0 && label == "高风险") 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(pulseScale)
                .background(
                    color = color.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = animatedCount.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OverallAssessment(isVisible: Boolean, riskCount: Int) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "综合建议",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (riskCount > 0) {
                        "该合同存在较高风险条款，建议与对方协商修改后再签署。特别是涉及押金和违约金的条款，建议参考《民法典》相关规定进行修改。"
                    } else {
                        "该合同整体风险较低，建议仔细阅读各项条款后再签署。"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RiskItemCard(
    item: RiskItem,
    isVisible: Boolean,
    delayMs: Long
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(delayMs.toLong())
            visible = true
        }
    }

    val backgroundColor: Color
    val borderColor: Color
    val icon: ImageVector
    val levelText: String

    when (item.level) {
        RiskLevel.HIGH -> {
            backgroundColor = RiskHighBg
            borderColor = RiskHigh
            icon = Icons.Default.Close
            levelText = "高风险"
        }
        RiskLevel.MEDIUM -> {
            backgroundColor = RiskMediumBg
            borderColor = RiskMedium
            icon = Icons.Default.Warning
            levelText = "中风险"
        }
        RiskLevel.LOW -> {
            backgroundColor = RiskLowBg
            borderColor = RiskLow
            icon = Icons.Default.Check
            levelText = "低风险"
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.95f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "scale"
    )

    val borderAlpha by animateFloatAsState(
        targetValue = if (item.level == RiskLevel.HIGH) 0.6f else 0.3f,
        animationSpec = tween(300),
        label = "borderAlpha"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 3 }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .scale(scale)
                .shadow(
                    elevation = if (item.level == RiskLevel.HIGH) 6.dp else 2.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = borderColor.copy(alpha = if (item.level == RiskLevel.HIGH) 0.3f else 0.1f)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                borderColor.copy(alpha = borderAlpha)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                color = backgroundColor,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = borderColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = levelText,
                            style = MaterialTheme.typography.labelSmall,
                            color = borderColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "原文条款",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.clause,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = borderColor.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "修改建议",
                            style = MaterialTheme.typography.labelSmall,
                            color = borderColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.suggestion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

