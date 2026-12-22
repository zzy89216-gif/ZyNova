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
                "src/main/upstream-original/kotlin",
                "src/main/original/kotlin",
                "src/main/upstream-modified/kotlin"
            )
            kotlin.srcDirs(
                "src/main/upstream-original/kotlin",
                "src/main/original/kotlin",
                "src/main/upstream-modified/kotlin"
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