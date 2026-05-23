import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// 从 local.properties 读取 API 凭据，编译时注入到 BuildConfig
val localProps = Properties()
val localFile = rootProject.file("local.properties")
if (localFile.exists()) {
    localProps.load(localFile.inputStream())
}

android {
    namespace = "com.example.lawguard"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.lawguard"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true

        buildConfigField("String", "DELI_APP_ID", "\"${localProps.getProperty("DELI_APP_ID", "")}\"")
        buildConfigField("String", "DELI_SECRET", "\"${localProps.getProperty("DELI_SECRET", "")}\"")

        // 腾讯云 OCR 配置
        buildConfigField("String", "TENCENT_APP_ID", "\"${localProps.getProperty("TENCENT_APP_ID", "")}\"")
        buildConfigField("String", "TENCENT_SECRET_ID", "\"${localProps.getProperty("TENCENT_SECRET_ID", "")}\"")
        buildConfigField("String", "TENCENT_SECRET_KEY", "\"${localProps.getProperty("TENCENT_SECRET_KEY", "")}\"")

        // 腾讯混元(元器)智能体 API 配置 - 法律问答
        buildConfigField("String", "HUNYUAN_APP_ID", "\"${localProps.getProperty("HUNYUAN_APP_ID", "")}\"")
        buildConfigField("String", "HUNYUAN_APP_KEY", "\"${localProps.getProperty("HUNYUAN_APP_KEY", "")}\"")

        // chat_type: published | preview（默认 published）
        buildConfigField("String", "HUNYUAN_CHAT_TYPE", "\"${localProps.getProperty("HUNYUAN_CHAT_TYPE", "published")}\"")
        // version 为空时由平台使用默认版本
        buildConfigField("String", "HUNYUAN_VERSION", "\"${localProps.getProperty("HUNYUAN_VERSION", "")}\"")

        // 腾讯混元(元器)智能体 API 配置 - 合同审查
        buildConfigField("String", "HUNYUAN_CONTRACT_APP_ID", "\"${localProps.getProperty("HUNYUAN_CONTRACT_APP_ID", "")}\"")
        buildConfigField("String", "HUNYUAN_CONTRACT_APP_KEY", "\"${localProps.getProperty("HUNYUAN_CONTRACT_APP_KEY", "")}\"")
        buildConfigField("String", "HUNYUAN_CONTRACT_CHAT_TYPE", "\"${localProps.getProperty("HUNYUAN_CONTRACT_CHAT_TYPE", "published")}\"")
        buildConfigField("String", "HUNYUAN_CONTRACT_VERSION", "\"${localProps.getProperty("HUNYUAN_CONTRACT_VERSION", "")}\"")

        // 腾讯云 COS 配置
        buildConfigField("String", "TENCENT_COS_BUCKET_NAME", "\"${localProps.getProperty("TENCENT_COS_BUCKET_NAME", "")}\"")
        buildConfigField("String", "TENCENT_COS_REGION", "\"${localProps.getProperty("TENCENT_COS_REGION", "")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlin)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.datastore.preferences)

    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")

    // CameraX for OCR
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)

    // Image loading
    implementation(libs.coil.compose)

    // Apache POI for .docx text extraction
    implementation(libs.apache.poi)
}
