# LawGuard

LawGuard 是一个面向大学生法律场景的 Android 应用，提供三条核心能力：

- 法律问答（AI 助手）
- 合同审查（拍照/上传 + 风险分析）
- 案例与法规检索

项目基于 Kotlin + Jetpack Compose + Hilt + Retrofit + Room + DataStore 构建。

## 功能概览

- **法律问答**：围绕租房纠纷、兼职维权、实习权益等场景进行多轮咨询。
- **合同审查**：拍照或上传合同后，进行风险识别与建议输出。
- **法律检索**：检索案例与法规并查看详情。
- **搜索历史**：本地保存检索关键词，支持历史回看。

## 技术栈

- Kotlin / Coroutines / Flow
- Jetpack Compose + Material3
- Hilt（依赖注入）
- Retrofit + OkHttp + Kotlinx Serialization
- Room（搜索历史）
- DataStore（用户偏好）
- CameraX（合同拍照）

## 目录结构（核心）

```text
app/src/main/java/com/example/lawguard/
├─ ui/        # Compose 页面、导航、ViewModel
├─ domain/    # 领域模型、仓库接口、用例
├─ data/      # Repository 实现、远程 API、本地数据源
└─ di/        # Hilt 模块（Network/Repository/Database/DataStore）
```

## 环境要求

- Android Studio（建议最新稳定版）
- JDK 11
- Android SDK（`compileSdk 36`，`minSdk 26`）
- Windows 使用 `gradlew.bat`；Git Bash/WSL/macOS/Linux 使用 `./gradlew`

## 快速开始

1. 克隆项目并在 Android Studio 打开。
2. 在仓库根目录创建/完善 `local.properties`（见下方配置项）。
3. 同步 Gradle。
4. 构建并运行：
   - Windows: `gradlew.bat assembleDebug`
   - 其他: `./gradlew assembleDebug`

## local.properties 配置

应用在编译时会从 `local.properties` 读取配置并注入 `BuildConfig`。请至少按需配置以下字段：

```properties
# Deli Legal
DELI_APP_ID=
DELI_SECRET=

# Tencent OCR
TENCENT_APP_ID=
TENCENT_SECRET_ID=
TENCENT_SECRET_KEY=

# Tencent COS
TENCENT_COS_BUCKET_NAME=
TENCENT_COS_REGION=

# Hunyuan（法律问答）
HUNYUAN_APP_ID=
HUNYUAN_APP_KEY=
HUNYUAN_CHAT_TYPE=published
HUNYUAN_VERSION=

# Hunyuan（合同审查）
HUNYUAN_CONTRACT_APP_ID=
HUNYUAN_CONTRACT_APP_KEY=
HUNYUAN_CONTRACT_CHAT_TYPE=published
HUNYUAN_CONTRACT_VERSION=
```

> 运行时可通过 `ApiConfig` 的 `isDeliConfigured()`、`isTencentOcrConfigured()`、`isCosConfigured()`、`isHunyuanConfigured()`、`isHunyuanContractConfigured()` 检查配置是否完整。

## 常用命令

- 构建 Debug APK：`gradlew.bat assembleDebug`
- 构建 Release APK：`gradlew.bat assembleRelease`
- 安装 Debug 到设备：`gradlew.bat :app:installDebug`
- 全量单元测试：`gradlew.bat test`
- app 模块单元测试：`gradlew.bat :app:test`
- 运行单个测试：`gradlew.bat :app:test --tests "com.example.lawguard.SomeTest"`
- 全量 Lint：`gradlew.bat lint`
- app 模块 Lint：`gradlew.bat :app:lint`
- 查看依赖树：`gradlew.bat :app:dependencies`

## 架构说明（Big Picture）

- **分层关系**：`ui -> domain -> data`，`di` 负责装配依赖。
- **入口**：`LawGuardApplication`（Hilt） + `MainActivity`（Compose 容器）。
- **导航**：`ui/navigation/Screen.kt` 定义路由；`NavHost.kt` 统一管理页面流转。
- **三条核心链路**：
  - 法律问答：`LegalQAScreen -> LegalQAViewModel -> LegalQaRepository`
  - 合同审查：`Contract*Screen -> ContractReviewViewModel -> CosRepository + ContractReviewRepository`
  - 法律检索：`LegalResearchScreen -> LegalResearchViewModel -> SearchCasesUseCase/SearchLawsUseCase`
- **本地存储**：Room 存搜索历史，DataStore 存轻量偏好。

## 已知注意事项

- 混元问答与混元合同审查是两套独立配置，请勿混用。
- 合同审查链路依赖 COS 与混元合同配置；未配置时应优先检查 `ApiConfig`。
- 路由参数经过 `Uri.encode/decode` 处理，传递复杂对象时请保持与现有实现一致。
