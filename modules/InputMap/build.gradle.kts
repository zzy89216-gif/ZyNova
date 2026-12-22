plugins {
    alias(libs.plugins.android.library)
}

android {
    // 代码物理分离：三类来源目录同属一个源集（见 meta/CODE_PROVENANCE.md）
    sourceSets {
        getByName("main") {
            java.srcDirs(
                "src/main/upstream-original/java",
                "src/main/original/java",
                "src/main/upstream-modified/java"
            )
            kotlin.srcDirs(
                "src/main/upstream-original/java",
                "src/main/original/java",
                "src/main/upstream-modified/java"
            )
        }
    }
    namespace = "com.movtery.inputmap"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}