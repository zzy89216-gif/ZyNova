import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    // 代码物理分离：三类来源目录同属一个源集（见 meta/CODE_PROVENANCE.md）
    sourceSets {
        getByName("main") {
            java.srcDirs(
                "../ZalithLauncher2-Original/ColorPicker/kotlin",
                "../ZyNova/ColorPicker/kotlin",
                "../ZalithLauncher2-Modified/ColorPicker/kotlin"
            )
            kotlin.srcDirs(
                "../ZalithLauncher2-Original/ColorPicker/kotlin",
                "../ZyNova/ColorPicker/kotlin",
                "../ZalithLauncher2-Modified/ColorPicker/kotlin"
            )
        }
    }
    namespace = "com.movtery.colorpicker"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.kotlinx.coroutines.android)
}