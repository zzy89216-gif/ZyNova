plugins {
    alias(libs.plugins.android.library)
}

android {
    // 代码物理分离：三类来源目录同属一个源集（见 meta/CODE_PROVENANCE.md）
    sourceSets {
        getByName("main") {
            java.srcDirs(
                "../ZalithLauncher2-Original/Terracotta/java",
                "../ZyNova/Terracotta/java",
                "../ZalithLauncher2-Modified/Terracotta/java"
            )
        }
    }
    namespace = "net.burningtnt.terracotta"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
    }

    lint {
        targetSdk = 34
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
}

dependencies {
    implementation(libs.androidx.appcompat)
}