plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}

android {
    namespace = "com.zynova.python.home"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.zynova.python.home"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // 只出 arm64，控制包体；x86 模拟器不支持（文档写明）
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
        chaquopy {
            version = "3.12"
            // 首版只用标准库子集，不装 pip 包（带原生代码的包不支持）
            pip {
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
}
