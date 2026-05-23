package com.example.lawguard.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import com.example.lawguard.ui.theme.SceneParttime
import com.example.lawguard.ui.theme.SceneRent
import com.example.lawguard.ui.theme.Secondary
import com.example.lawguard.ui.theme.Tertiary
import kotlinx.coroutines.delay

// Screen size categories
enum class ScreenSizeClass { COMPACT, MEDIUM, EXPANDED }

// Hot question data for each scenario
data class HotQuestionData(val internList: List<String>, val parttimeList: List<String>, val rentList: List<String>)

@Composable
private fun getScreenSizeClass(): ScreenSizeClass {
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp
    return when {
        screenWidthDp < 360 -> ScreenSizeClass.COMPACT
        screenWidthDp < 600 -> ScreenSizeClass.MEDIUM
        else -> ScreenSizeClass.EXPANDED
    }
}

@Composable
fun HomeScreen(
    onNavigateToQA: (String) -> Unit,
    onNavigateToContractReview: () -> Unit,
    onNavigateToLegalResearch: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Load knowledge items from assets (strip line numbers)
    val knowledgeItems = remember {
        try {
            context.assets.open("legal_knowledge.txt").bufferedReader().readLines()
                .filter { it.isNotBlank() }
                .map { line -> line.replaceFirst(Regex("^\\d+\\.\\s*"), "") }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Load hot questions by scenario
    val hotQuestionData = remember {
        HotQuestionData(
            internList = try {
                context.assets.open("hot_questions_intern.txt").bufferedReader().readLines().filter { it.isNotBlank() }
            } catch (e: Exception) { emptyList() },
            parttimeList = try {
                context.assets.open("hot_questions_parttime.txt").bufferedReader().readLines().filter { it.isNotBlank() }
            } catch (e: Exception) { emptyList() },
            rentList = try {
                context.assets.open("hot_questions_rent.txt").bufferedReader().readLines().filter { it.isNotBlank() }
            } catch (e: Exception) { emptyList() }
        )
    }

    LaunchedEffect(Unit) {
        delay(50)
        isVisible = true
    }

    val screenSizeClass = getScreenSizeClass()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Header
        HeroHeader(
            isVisible = isVisible,
            screenSizeClass = screenSizeClass
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Legal Knowledge Card
        LegalKnowledgeCard(
            isVisible = isVisible,
            knowledgeItems = knowledgeItems
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Main Feature - Legal QA
        LegalQASection(
            onNavigateToQA = { onNavigateToQA("") },
            isVisible = isVisible,
            screenSizeClass = screenSizeClass
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Features Section
        FeaturesSection(
            onNavigateToContractReview = onNavigateToContractReview,
            onNavigateToLegalResearch = onNavigateToLegalResearch,
            isVisible = isVisible,
            screenSizeClass = screenSizeClass
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Hot Questions Section
        HotQuestionsSection(
            onNavigateToQA = onNavigateToQA,
            isVisible = isVisible,
            hotQuestionData = hotQuestionData
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Footer
        Text(
            text = "为大学生提供智能法律服务",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        )
    }
}

@Composable
private fun HeroHeader(
    isVisible: Boolean,
    screenSizeClass: ScreenSizeClass
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.95f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "alpha"
    )

    val heroHeight = when (screenSizeClass) {
        ScreenSizeClass.COMPACT -> 130.dp
        ScreenSizeClass.EXPANDED -> 180.dp
        else -> 150.dp
    }

    val titleSize = when (screenSizeClass) {
        ScreenSizeClass.COMPACT -> MaterialTheme.typography.headlineMedium
        ScreenSizeClass.EXPANDED -> MaterialTheme.typography.displaySmall
        else -> MaterialTheme.typography.headlineLarge
    }

    val subtitleSize = when (screenSizeClass) {
        ScreenSizeClass.COMPACT -> MaterialTheme.typography.bodyMedium
        else -> MaterialTheme.typography.titleMedium
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .scale(scale)
    ) {
        // Gradient Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Decorative circle
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 20.dp, end = 24.dp)
                .size(70.dp)
                .background(
                    color = Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(50)
                )
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = alpha * 0.9f),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "法守护",
                    style = titleSize,
                    color = Color.White.copy(alpha = alpha),
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "懂法律，更懂你",
                style = subtitleSize,
                color = Color.White.copy(alpha = alpha * 0.85f),
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    accentColor: Color,
    icon: ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Accent bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .background(
                    color = accentColor,
                    shape = RoundedCornerShape(2.dp)
                )
        )
        Spacer(modifier = Modifier.width(10.dp))
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun LegalKnowledgeCard(
    isVisible: Boolean,
    knowledgeItems: List<String>
) {
    var cardVisible by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var textAlpha by remember { mutableStateOf(1f) }

    // Initial show
    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(100)
            cardVisible = true
        }
    }

    // 6-second rotation timer
    LaunchedEffect(isVisible) {
        if (!isVisible || knowledgeItems.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(6000)
            // Fade out
            textAlpha = 0f
            delay(300)
            // Change content
            var newIndex: Int
            do {
                newIndex = Random.nextInt(knowledgeItems.size)
            } while (newIndex == currentIndex && knowledgeItems.size > 1)
            currentIndex = newIndex
            // Fade in
            textAlpha = 1f
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (cardVisible) 1f else 0f,
        animationSpec = tween(500),
        label = "alpha"
    )
    val translateY by animateFloatAsState(
        targetValue = if (cardVisible) 0f else 10f,
        animationSpec = tween(500),
        label = "translateY"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = textAlpha,
        animationSpec = tween(300),
        label = "contentAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .alpha(alpha)
            .padding(start = translateY.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Tertiary.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = Tertiary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = Tertiary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "法律小知识",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (knowledgeItems.isNotEmpty()) knowledgeItems[currentIndex] else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f * contentAlpha),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(contentAlpha)
                )
            }
        }
    }
}

@Composable
private fun LegalQASection(
    onNavigateToQA: () -> Unit,
    isVisible: Boolean,
    screenSizeClass: ScreenSizeClass
) {
    var sectionVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(150)
            sectionVisible = true
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (sectionVisible) 1f else 0f,
        animationSpec = tween(500),
        label = "alpha"
    )

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .alpha(alpha)
    ) {
        // Section label with accent bar
        SectionLabel(
            text = "功能",
            accentColor = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Main card
        GlassMainFeatureCard(
            title = "法律咨询",
            description = "输入你的法律问题，AI律师为你解答",
            icon = Icons.Default.Gavel,
            onClick = onNavigateToQA,
            topColor = Color(0xFF2C2C2C),
            bottomColor = Color(0xFF4A4A4A)
        )
    }
}

@Composable
private fun GlassMainFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(100),
        label = "press"
    )

    val scale by animateFloatAsState(
        targetValue = if (pressProgress > 0.5f) 0.85f else 1f,
        animationSpec = tween(100),
        label = "scale"
    )

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                isPressed = true
                onClick()
            }
            .scale(scale)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                spotColor = topColor.copy(alpha = 0.25f)
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            topColor.copy(alpha = 0.7f),
                            bottomColor.copy(alpha = 0.9f)
                        )
                    ),
                    shape = shape
                )
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 1.5.dp,
                    color = topColor.copy(alpha = 0.3f),
                    shape = shape
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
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
private fun HotQuestionsSection(
    onNavigateToQA: (String) -> Unit,
    isVisible: Boolean,
    hotQuestionData: HotQuestionData
) {
    var sectionVisible by remember { mutableStateOf(false) }

    // Current indices for each scenario
    var internIndex by remember { mutableIntStateOf(0) }
    var parttimeIndex by remember { mutableIntStateOf(0) }
    var rentIndex by remember { mutableIntStateOf(0) }

    // Alpha values for each card's fade animation
    var internAlpha by remember { mutableStateOf(1f) }
    var parttimeAlpha by remember { mutableStateOf(1f) }
    var rentAlpha by remember { mutableStateOf(1f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(250)
            sectionVisible = true
        }
    }

    // 5-second rotation timer for intern
    LaunchedEffect(isVisible, hotQuestionData.internList) {
        if (!isVisible || hotQuestionData.internList.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(5000)
            internAlpha = 0f
            delay(300)
            internIndex = (internIndex + 1) % hotQuestionData.internList.size
            internAlpha = 1f
        }
    }

    // 5-second rotation timer for parttime
    LaunchedEffect(isVisible, hotQuestionData.parttimeList) {
        if (!isVisible || hotQuestionData.parttimeList.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(5000)
            parttimeAlpha = 0f
            delay(300)
            parttimeIndex = (parttimeIndex + 1) % hotQuestionData.parttimeList.size
            parttimeAlpha = 1f
        }
    }

    // 5-second rotation timer for rent
    LaunchedEffect(isVisible, hotQuestionData.rentList) {
        if (!isVisible || hotQuestionData.rentList.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(5000)
            rentAlpha = 0f
            delay(300)
            rentIndex = (rentIndex + 1) % hotQuestionData.rentList.size
            rentAlpha = 1f
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (sectionVisible) 1f else 0f,
        animationSpec = tween(500),
        label = "alpha"
    )

    val internAlphaAnim by animateFloatAsState(
        targetValue = internAlpha,
        animationSpec = tween(300),
        label = "internAlpha"
    )
    val parttimeAlphaAnim by animateFloatAsState(
        targetValue = parttimeAlpha,
        animationSpec = tween(300),
        label = "parttimeAlpha"
    )
    val rentAlphaAnim by animateFloatAsState(
        targetValue = rentAlpha,
        animationSpec = tween(300),
        label = "rentAlpha"
    )

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .alpha(alpha)
    ) {
        // Section label with accent - using Primary for brand consistency
        SectionLabel(
            text = "热门问题",
            accentColor = MaterialTheme.colorScheme.primary,
            icon = Icons.Default.Quiz
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Three scenario cards
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Internship card
            if (hotQuestionData.internList.isNotEmpty()) {
                HotQuestionItem(
                    question = hotQuestionData.internList[internIndex],
                    onClick = { onNavigateToQA(hotQuestionData.internList[internIndex]) },
                    delayMs = 0L,
                    accentColor = SceneRent,
                    alpha = internAlphaAnim
                )
            }

            // Part-time card
            if (hotQuestionData.parttimeList.isNotEmpty()) {
                HotQuestionItem(
                    question = hotQuestionData.parttimeList[parttimeIndex],
                    onClick = { onNavigateToQA(hotQuestionData.parttimeList[parttimeIndex]) },
                    delayMs = 50L,
                    accentColor = SceneParttime,
                    alpha = parttimeAlphaAnim
                )
            }

            // Rent card
            if (hotQuestionData.rentList.isNotEmpty()) {
                HotQuestionItem(
                    question = hotQuestionData.rentList[rentIndex],
                    onClick = { onNavigateToQA(hotQuestionData.rentList[rentIndex]) },
                    delayMs = 100L,
                    accentColor = Secondary,
                    alpha = rentAlphaAnim
                )
            }
        }
    }
}

@Composable
private fun HotQuestionItem(
    question: String,
    onClick: () -> Unit,
    delayMs: Long,
    accentColor: Color,
    alpha: Float = 1f
) {
    var itemVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(delayMs)
        itemVisible = true
    }

    val visibleAlpha by animateFloatAsState(
        targetValue = if (itemVisible) 1f else 0f,
        animationSpec = tween(300),
        label = "visibleAlpha"
    )
    val translateX by animateFloatAsState(
        targetValue = if (itemVisible) 0f else 20f,
        animationSpec = tween(300),
        label = "translateX"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(visibleAlpha * alpha)
            .padding(start = translateX.dp)
            .clickable(onClick = onClick)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = accentColor.copy(alpha = 0.15f)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colored left accent bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .background(
                        color = accentColor,
                        shape = RoundedCornerShape(2.dp)
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = question,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FeaturesSection(
    onNavigateToContractReview: () -> Unit,
    onNavigateToLegalResearch: () -> Unit,
    isVisible: Boolean,
    screenSizeClass: ScreenSizeClass
) {
    var sectionVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(450)
            sectionVisible = true
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (sectionVisible) 1f else 0f,
        animationSpec = tween(500),
        label = "alpha"
    )

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .alpha(alpha)
    ) {


        // Feature cards
        if (screenSizeClass == ScreenSizeClass.EXPANDED) {
            // Two columns on large screens
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassMainFeatureCard(
                    title = "合同审查",
                    description = "拍照识别合同风险",
                    icon = Icons.Default.CameraAlt,
                    onClick = onNavigateToContractReview,
                    modifier = Modifier.weight(1f),
                    topColor = Color(0xFF2C2C2C),
                    bottomColor = Color(0xFF4A4A4A)
                )
                GlassMainFeatureCard(
                    title = "案例/法规检索",
                    description = "查找相关案例/法规",
                    icon = Icons.Default.Search,
                    onClick = onNavigateToLegalResearch,
                    modifier = Modifier.weight(1f),
                    topColor = Color(0xFF2C2C2C),
                    bottomColor = Color(0xFF4A4A4A)
                )
            }
        } else {
            // Stacked on compact/medium
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassMainFeatureCard(
                    title = "合同审查",
                    description = "拍照识别合同风险",
                    icon = Icons.Default.CameraAlt,
                    onClick = onNavigateToContractReview,
                    modifier = Modifier.fillMaxWidth(),
                    topColor = Color(0xFF2C2C2C),
                    bottomColor = Color(0xFF4A4A4A)
                )
                GlassMainFeatureCard(
                    title = "案例法规检索",
                    description = "查找相关案例法规",
                    icon = Icons.Default.Search,
                    onClick = onNavigateToLegalResearch,
                    modifier = Modifier.fillMaxWidth(),
                    topColor = Color(0xFF2C2C2C),
                    bottomColor = Color(0xFF4A4A4A)
                )
            }
        }
    }
}

