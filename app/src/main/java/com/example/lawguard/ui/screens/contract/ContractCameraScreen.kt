package com.example.lawguard.ui.screens.contract

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import coil.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.lawguard.domain.model.ContractScenario
import com.example.lawguard.ui.theme.SceneRent
import java.io.File
import java.io.FileOutputStream
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

private const val TAG = "ContractCameraScreen"
private const val TEMP_FILE_PREFIX = "contract_"
private const val TEMP_FILE_EXTENSION = ".jpg"

data class CapturedImage(
    val filePath: String,
    val base64: String,
    val name: String = "contract_${System.currentTimeMillis()}.jpg"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractCameraScreen(
    contractType: String,
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onImageCaptured: (String, String) -> Unit, // (contractType, imagePath)
    onError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Parse contract type
    val scenario = remember(contractType) {
        when (contractType.lowercase()) {
            "rent" -> ContractScenario.RENT
            "parttime" -> ContractScenario.PART_TIME
            "intern" -> ContractScenario.INTERNSHIP
            else -> ContractScenario.RENT
        }
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var isCapturing by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var capturedImage by remember { mutableStateOf<CapturedImage?>(null) }
    // previewMode: true = preview/confirm UI, false = camera UI
    var previewMode by remember { mutableStateOf(false) }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            onError("需要相机权限才能拍摄合同")
        }
    }

    // Gallery picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val bytes = inputStream.readBytes()
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    val tempFile = File.createTempFile(
                        TEMP_FILE_PREFIX, TEMP_FILE_EXTENSION, context.cacheDir
                    )
                    FileOutputStream(tempFile).use { fos -> fos.write(bytes) }
                    capturedImage = CapturedImage(
                        filePath = tempFile.absolutePath,
                        base64 = base64,
                        name = it.lastPathSegment ?: "gallery_image.jpg"
                    )
                    previewMode = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gallery image load failed", e)
                onError("图片加载失败: ${e.message}")
            }
        }
    }

    // Request permission on launch
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // CameraX components
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "拍摄合同",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.Black)
        ) {
            if (!hasCameraPermission) {
                // No permission state
                NoCameraPermissionContent(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                )
            } else if (previewMode && capturedImage != null) {
                CapturedPreviewSingle(
                    image = capturedImage!!,
                    onRetake = {
                        File(capturedImage!!.filePath).delete()
                        capturedImage = null
                        previewMode = false
                    },
                    onConfirm = {
                        capturedImage?.let {
                            onImageCaptured(contractType, it.filePath)
                        }
                    }
                )
            } else {
                // Camera preview
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Camera Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                PreviewView(ctx).apply {
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    previewView = this
                                    setOnTouchListener { _, event ->
                                        // Pinch-to-zoom via CameraX PreviewView
                                        false
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                        )

                        // Camera guide overlay
                        CameraGuideOverlay()

                        // Start camera when previewView is available
                        LaunchedEffect(previewView) {
                            previewView?.let { pv ->
                                runCatching {
                                    cameraProviderFuture.get()
                                }.onSuccess { cameraProvider ->
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(pv.surfaceProvider)
                                    }
                                    imageCapture = ImageCapture.Builder()
                                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                                        .build()
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageCapture
                                    )
                                }.onFailure { e ->
                                    Log.e(TAG, "Camera initialization failed", e)
                                    onError("相机初始化失败: ${e.message}")
                                }
                            }
                        }
                    }

                    // Bottom Controls
                    CameraControls(
                        isCapturing = isCapturing,
                        flashEnabled = flashEnabled,
                        onCapture = {
                            if (isCapturing) return@CameraControls

                            isCapturing = true
                            imageCapture?.let { capture ->
                                captureImageToFile(
                                    context = context,
                                    imageCapture = capture,
                                    flashEnabled = flashEnabled,
                                    executor = cameraExecutor,
                                    onSuccess = { path, base64 ->
                                        capturedImage = CapturedImage(filePath = path, base64 = base64)
                                        previewMode = true
                                        isCapturing = false
                                    },
                                    onError = { error ->
                                        Log.e(TAG, "Image capture failed", error)
                                        onError("拍摄失败: ${error.message}")
                                        isCapturing = false
                                    }
                                )
                            } ?: run {
                                isCapturing = false
                                onError("相机未就绪，请稍后重试")
                            }
                        },
                        onGalleryClick = {
                            galleryLauncher.launch("image/*")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraGuideOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Corner guides
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(40.dp)
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(SceneRent, SceneRent.copy(alpha = 0.5f))
                    ),
                    shape = RoundedCornerShape(topStart = 24.dp)
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(40.dp)
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(SceneRent, SceneRent.copy(alpha = 0.5f))
                    ),
                    shape = RoundedCornerShape(topEnd = 24.dp)
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(40.dp)
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(SceneRent, SceneRent.copy(alpha = 0.5f))
                    ),
                    shape = RoundedCornerShape(bottomStart = 24.dp)
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(40.dp)
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(SceneRent, SceneRent.copy(alpha = 0.5f))
                    ),
                    shape = RoundedCornerShape(bottomEnd = 24.dp)
                )
        )

        // Guide text
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "将合同置于框内",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "确保文字清晰可见",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CameraControls(
    isCapturing: Boolean,
    flashEnabled: Boolean,
    onCapture: () -> Unit,
    onGalleryClick: () -> Unit
) {
    AnimatedVisibility(
        visible = !isCapturing,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black,
                            Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TipItem(icon = Icons.Default.Check, text = "光线充足")
                    TipItem(icon = Icons.Default.Check, text = "文字清晰")
                    TipItem(icon = Icons.Default.Check, text = "页面平整")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Camera Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gallery button
                    IconButton(
                        onClick = onGalleryClick,
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "相册",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Capture button
                    val scale by animateFloatAsState(
                        targetValue = if (isCapturing) 0.9f else 1f,
                        animationSpec = tween(200),
                        label = "captureScale"
                    )

                    IconButton(
                        onClick = onCapture,
                        modifier = Modifier
                            .size(80.dp)
                            .scale(scale)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(SceneRent, SceneRent.copy(alpha = 0.8f))
                                ),
                                shape = CircleShape
                            )
                            .border(
                                width = 4.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                    ) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Camera,
                                contentDescription = "拍摄",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Placeholder for balance
                    Box(modifier = Modifier.size(52.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action hint
                Text(
                    text = "点击按钮拍摄合同照片",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TipItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SceneRent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun NoCameraPermissionContent(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Camera,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "需要相机权限",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "请授予相机权限以拍摄合同照片",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        IconButton(
            onClick = onRequestPermission,
            modifier = Modifier
                .size(60.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(SceneRent, SceneRent.copy(alpha = 0.8f))
                    ),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = "授权相机",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun CapturedPreviewSingle(
    image: CapturedImage,
    onRetake: () -> Unit,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = base64ToFileUri(context, image.base64),
                contentDescription = "已拍摄合同",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onRetake,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Camera, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("重新拍摄", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }

            IconButton(
                onClick = onConfirm,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .background(
                        Brush.linearGradient(listOf(SceneRent, SceneRent.copy(alpha = 0.8f))),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("开始分析", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

        }
    }
}

/**
 * 拍摄图片并保存到临时文件（使用 CameraX 直接落盘，避免手工 YUV 转换兼容性问题）
 */
private fun captureImageToFile(
    context: Context,
    imageCapture: ImageCapture,
    flashEnabled: Boolean,
    executor: java.util.concurrent.Executor,
    onSuccess: (String, String) -> Unit, // (filePath, base64)
    onError: (Exception) -> Unit
) {
    imageCapture.flashMode = if (flashEnabled) {
        ImageCapture.FLASH_MODE_ON
    } else {
        ImageCapture.FLASH_MODE_OFF
    }

    val tempFile = File.createTempFile(
        TEMP_FILE_PREFIX,
        TEMP_FILE_EXTENSION,
        context.cacheDir
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                try {
                    val jpegBytes = tempFile.readBytes()
                    val base64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                    Log.d(TAG, "Captured file: ${tempFile.absolutePath}, base64 len: ${base64.length}")
                    Handler(Looper.getMainLooper()).post {
                        onSuccess(tempFile.absolutePath, base64)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Read saved image failed", e)
                    tempFile.delete()
                    Handler(Looper.getMainLooper()).post {
                        onError(e)
                    }
                }
            }

            override fun onError(exception: ImageCaptureException) {
                tempFile.delete()
                Handler(Looper.getMainLooper()).post {
                    onError(exception)
                }
            }
        }
    )
}

private fun base64ToFileUri(context: Context, base64: String): Uri {
    val bytes = Base64.decode(base64, Base64.NO_WRAP)
    val file = File(context.cacheDir, "preview_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { it.write(bytes) }
    return Uri.fromFile(file)
}
