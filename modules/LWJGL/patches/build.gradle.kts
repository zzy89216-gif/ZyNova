plugins {
    java
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

// 代码物理分离：三类来源目录同属一个源集（见 meta/CODE_PROVENANCE.md）
sourceSets {
    main {
        java.srcDirs(
            "src/main/upstream-original/java",
            "src/main/original/java",
            "src/main/upstream-modified/java"
        )
    }
}
