import com.android.build.api.variant.impl.VariantOutputImpl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    id("com.google.devtools.ksp")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("com.movtery.buildkeys")
}

val zalithPackageName = "com.movtery.zalithlauncher"
val zynovaPackageName = "com.zynova.launcher"
val launcherAPPName = project.findProperty("launcher_app_name") as? String ?: error("The \"launcher_app_name\" property is not set in gradle.properties.")
val launcherName = project.findProperty("launcher_name") as? String ?: error("The \"launcher_name\" property is not set in gradle.properties.")
val launcherShortName = project.findProperty("launcher_short_name") as? String ?: error("The \"launcher_short_name\" property is not set in gradle.properties.")
val launcherUrl = project.findProperty("url_home") as? String ?: error("The \"url_home\" property is not set in gradle.properties.")

val launcherVersionCode = (project.findProperty("launcher_version_code") as? String)?.toIntOrNull() ?: error("The \"launcher_version_code\" property is not set as an integer in gradle.properties.")
val launcherVersionName = project.findProperty("launcher_version_name") as? String ?: error("The \"launcher_version_name\" property is not set in gradle.properties.")

//APK 文件名只取版本号数字部分：将来 versionName 若带后缀（例如「28.1.1 beta」），
//空格会被 GitHub 转成点，产出带后缀的名字；这里固定只取数字部分。
val launcherVersionFileTag = launcherVersionName.substringBefore(' ').trim()

val defaultOAuthClientID = project.findProperty("oauth_client_id") as? String
val defaultStorePassword = project.findProperty("default_store_password") as? String ?: error("The \"default_store_password\" property is not set in gradle.properties.")
val defaultKeyPassword = project.findProperty("default_key_password") as? String ?: error("The \"default_key_password\" property is not set in gradle.properties.")
val defaultCurseForgeApiKey = project.findProperty("curseforge_api_key") as? String

/**
 * 发版出全架构：通用包 `ZyNova-<版本>.apk`（全部 ABI，官网/README 只链这个）
 * + 分架构包 `ZyNova-<版本>-<abi>.apk`（arm64-v8a / armeabi-v7a / x86 / x86_64，
 * 只在 Release 资产里提供）+ `mapping.universal.zip`。
 */
val projectArch: String = "all"

fun getKeyFromLocal(envKey: String, fileName: String? = null, default: String? = null): String {
    //⚠️ CI 中**未配置**的 Secrets 会以空字符串注入环境变量。
    //如果把空字符串当成有效值，本地密钥文件与 gradle.properties 里的兜底配置
    //就永远不会生效（例如 CurseForge API Key 缺失会让官方接口固定 403）。
    val key = System.getenv(envKey)?.takeIf { it.isNotBlank() }
    return key ?: fileName?.let {
        val file = File(rootDir, fileName)
        if (file.canRead() && file.isFile) {
            file.readText().trim().takeIf { text -> text.isNotEmpty() }
        } else null
    } ?: default?.takeIf { it.isNotBlank() } ?: run {
        logger.warn("BUILD: $envKey not set; related features may throw exceptions.")
        ""
    }
}

android {
    // 代码物理分离：三类来源目录同属一个源集，包名不变（见 meta/CODE_PROVENANCE.md）
    sourceSets {
        getByName("main") {
            java.directories.addAll(listOf(
                "../ZalithLauncher2-Original/ZalithLauncher/java",
                "../ZyNova/ZalithLauncher/java",
                "../ZalithLauncher2-Modified/ZalithLauncher/java"
            ).map { file(it) })
            kotlin.directories.addAll(listOf(
                "../ZalithLauncher2-Original/ZalithLauncher/java",
                "../ZyNova/ZalithLauncher/java",
                "../ZalithLauncher2-Modified/ZalithLauncher/java"
            ).map { file(it) })
        }
        getByName("test") {
            java.directories.addAll(listOf(
                "../ZalithLauncher2-Original/ZalithLauncher-test/java",
                "../ZyNova/ZalithLauncher-test/java",
                "../ZalithLauncher2-Modified/ZalithLauncher-test/java"
            ).map { file(it) })
            kotlin.directories.addAll(listOf(
                "../ZalithLauncher2-Original/ZalithLauncher-test/java",
                "../ZyNova/ZalithLauncher-test/java",
                "../ZalithLauncher2-Modified/ZalithLauncher-test/java"
            ).map { file(it) })
        }
    }
    namespace = zalithPackageName
    compileSdk = 37

    //仅用于维护者本地/CI 的「干净构建」：默认 false，正式分发包必须保持 false。
    val disableIntegrity = (project.findProperty("disableIntegrity") as? String)?.toBoolean() ?: false

    signingConfigs {
        create("releaseBuild") {
            storeFile = file("zalith_launcher_debug.jks")
            storePassword = defaultStorePassword
            keyAlias = "movtery_zalith_debug"
            keyPassword = defaultKeyPassword
        }
        create("debugBuild") {
            storeFile = file("zalith_launcher_debug.jks")
            storePassword = defaultStorePassword
            keyAlias = "movtery_zalith_debug"
            keyPassword = defaultKeyPassword
        }
    }

    defaultConfig {
        applicationId = zynovaPackageName
        minSdk = 26
        targetSdk = 34
        versionCode = launcherVersionCode
        versionName = launcherVersionName
        manifestPlaceholders["launcher_name"] = launcherAPPName
        buildConfigField("boolean", "DISABLE_INTEGRITY", disableIntegrity.toString())
    }

    flavorDimensions += "abi"
    productFlavors {
        create("universal") {
            dimension = "abi"
        }
        //Starling 真内置只进 arm64-v8a 分包：Java 层源码在
        //src/arm64/java，Rust 原生库与资产构建时从哈希固定的官方
        //0.9.3 包解入同一 APK（见下方 extractStarlingNative），
        //不二次安装。塞进通用包会让官网只链的通用包白涨体积，
        //其它架构也用不上。splits 产出的
        //arm64-v8a 包改由这个 flavor 出（见 androidComponents 输出开关），
        //universal flavor 的 arm64-v8a split 关闭，避免同名重复包。
        create("arm64") {
            dimension = "abi"
            ndk {
                abiFilters += "arm64-v8a"
            }
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            isUniversalApk = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("releaseBuild")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            signingConfig = signingConfigs.getByName("debugBuild")
        }
    }

    ndkVersion = "25.2.9519653"

    externalNativeBuild {
        ndkBuild {
            path = file("src/main/jni/Android.mk")
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
            pickFirsts += listOf("**/libbytehook.so")
            // Starling 内置原生库（arm64 flavor 构建时解入）：与依赖 AAR
            // 同名时以随包版本为准，且不剥离（上游已剥离，二次剥离
            // 可能破坏原生模组符号匹配）。
            val starlingLibs = listOf(
                "libadrenotools.so", "libc++_shared.so", "libemutls.so",
                "libfile_redirect_hook.so", "libhook_impl.so", "libjei.so",
                "libmain_hook.so", "libmod_api.so", "libmod_vocab.so",
                "libstarling_java.so", "libstarling_javac.so",
                "libsunrise_android.so", "libsunrise_core.so",
                "libsunrise_mod_host.so", "libsunrise_mod_runtime.so"
            )
            pickFirsts += starlingLibs.map { "**/$it" }
            keepDebugSymbols += starlingLibs.map { "**/$it" }
            // libfrpc.so 是樱花 frpc 的可执行文件（Go + UPX），不是真正的共享库；
            // 必须阻止 AGP 用 llvm-strip 处理它，否则会破坏 UPX 头部导致无法启动。
            keepDebugSymbols += listOf("**/libfrpc.so")
        }
    }

    compileOptions {
        // sora-editor language-textmate
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
        prefab = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            //让 android.util.Log 等框架方法在本地单测中返回默认值而非抛出异常
            isReturnDefaultValues = true
        }
    }

}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            if (output is VariantOutputImpl) {
                val baseName = "$launcherName-${if (variant.buildType == "release") launcherVersionFileTag else "Debug-$launcherVersionFileTag"}"
                //通用包无后缀（官网/README 只链它）；分架构包带 ABI 后缀，只进 Release 资产
                val abi = output.filters.firstOrNull { it.filterType.name == "ABI" }?.identifier
                output.outputFileName = if (abi.isNullOrBlank()) "$baseName.apk" else "$baseName-$abi.apk"
                //Starling 内置只在 arm64 flavor 的 arm64-v8a 输出里：
                //arm64 flavor 的通用输出关掉（内容只有 arm64 且带内嵌包，
                //不能冒充通用包），universal flavor 的 arm64-v8a split 关掉
                //(由 arm64 flavor 出同名包，避免重复资产互相覆盖)
                output.enable = if (variant.flavorName == "arm64") {
                    abi == "arm64-v8a"
                } else {
                    abi != "arm64-v8a"
                }
            }
        }
    }
}



// Starling 真内置（arm64 flavor）：Java 层源码已合并在 src/arm64/java，
// Rust 原生库（单个 .so 超过 GitHub 100MB 文件上限，不能直接入库）与
// 资产在构建时从仓库内哈希固定的官方 Starling 0.9.3 包解出到生成目录，
// 再随 arm64-v8a 包一起打包——运行时直接在 ZyNova 内启动，不二次安装。
// 官方包本身不进 APK（放在模块 starling/ 目录，不在 assets 源集）。
val starlingApk = file("starling/starling-0.9.3-arm64-v8a.apk")
val starlingGenerated = layout.buildDirectory.dir("generated/starling")
val extractStarlingNative by tasks.registering(Copy::class) {
    description = "Extract Starling native libraries and assets from the pinned official package"
    from(zipTree(starlingApk)) {
        include("lib/arm64-v8a/*.so")
        eachFile { path = "jniLibs/arm64-v8a/$name" }
    }
    from(zipTree(starlingApk)) {
        include("assets/**")
        eachFile { path = "assets/" + path.removePrefix("assets/") }
    }
    into(starlingGenerated)
    doLast {
        val libs = starlingGenerated.get().dir("jniLibs/arm64-v8a").asFile
        check(libs.resolve("libsunrise_android.so").isFile) {
            "Starling native library missing after extraction"
        }
    }
}

android {
    sourceSets {
        getByName("arm64") {
            jniLibs.directories.add(starlingGenerated.get().dir("jniLibs").asFile)
            assets.directories.add(starlingGenerated.get().dir("assets").asFile)
        }
    }
}

tasks.named("preBuild") {
    dependsOn(extractStarlingNative)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
        )
    }
}

buildKeys {
    string("OAUTH_CLIENT_ID", getKeyFromLocal("OAUTH_CLIENT_ID", ".oauth_client_id.txt", defaultOAuthClientID), true)
    string("LAUNCHER_NAME", launcherAPPName, true)
    string("LAUNCHER_IDENTIFIER", launcherName, true)
    string("LAUNCHER_SHORT_NAME", launcherShortName, true)
    string("URL_HOME", launcherUrl, true)
    string("CURSEFORGE_API", getKeyFromLocal("CURSEFORGE_API_KEY", ".curseforge_api.txt", defaultCurseForgeApiKey), true)
    string("BUILD_ARCH", projectArch)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.nav3)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.constraintlayout.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.webkit)
    implementation(libs.documentfile)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.coil.svg)
    implementation(libs.coil.network.ktor3)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.material)
    implementation(libs.material.color.utilities)
    implementation(libs.materialKolor)
    implementation(libs.reorderable)
    implementation(libs.richtext.commonmark)
    implementation(libs.richtext.ui)
    implementation(libs.richtext.ui.material3)
    implementation(platform(libs.editor.bom))
    implementation(libs.editor)
    implementation(libs.editor.language.textmate)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.dev.haze)
    implementation(libs.dev.haze.blur)
    //Project
    implementation(project(":LayerController"))
    implementation(project(":ColorPicker"))
    implementation(project(":Terracotta"))
    implementation(project(":InputMap"))
    //Utils
    implementation(libs.bytehook)
    implementation(libs.gson)
    implementation(libs.commons.io)
    implementation(libs.commons.codec)
    implementation(libs.commons.compress)
    implementation(libs.xz)
    implementation(libs.zip4j)
    implementation(libs.okio)
    implementation(libs.okhttp)
    implementation(libs.ktor.http)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cio)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.minidns.hla)
    implementation(libs.toml4j)
    implementation(libs.maven.artifact)
    implementation(libs.mmkv)
    implementation(libs.fishnet)
    implementation(libs.process.phoenix)
    implementation(libs.lunarcalendar)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))
    //Safe
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.sqlcipher.android)
    ksp(libs.androidx.room.compiler)
    //Support
    implementation(libs.proxy.client.android)
    //Hilt
    implementation(libs.dagger.hilt.android)
    ksp(libs.dagger.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    //Test
    testImplementation(libs.junit)
    //本地单测里用真 org.json（android.jar 里的是 stub，方法全返回默认值）
    testImplementation("org.json:json:20240303")
    testImplementation(libs.mockwebserver3)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
}
