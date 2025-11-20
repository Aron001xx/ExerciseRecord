plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android) // 使用版本库里的 Hilt 插件
    alias(libs.plugins.ksp)          // 给 Room 用 KSP
    id("kotlin-kapt")                // 目前 Hilt 仍然用 kapt
}

android {
    namespace = "com.galaxy.exerciserecord"

    // 如果你之前有自己封装的 release(36) 方法，可以保留；
    // 否则简单写成这样就行：
    compileSdk = 36

    defaultConfig {
        applicationId = "com.galaxy.exerciserecord"
        minSdk = 24
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        dataBinding = true
        // 如果你以后想用 ViewBinding，也可以一起开：
        // viewBinding = true
    }

    compileOptions {
        // Kotlin 2.2.21 + AGP 8.13.1 完全支持 Java 21
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlinOptions {
        jvmTarget = "21"
    }
}
hilt{
    enableAggregatingTask=false
}
dependencies {
    // 基础依赖
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    // 测试
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Lifecycle（ViewModel + LiveData）
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // 新项目一般不需要 lifecycle-compiler 了，就不再加 kapt(libs.androidx.lifecycle.compiler)

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // 如果你暂时不用 Compose，可以先不加这两个：
    // implementation(libs.androidx.hilt.navigation.compose)
    // implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // Room（使用 KSP，而不是 kapt）
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.androidx.room.testing)

    // Navigation Component
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // 图表库 - MPAndroidChart
    implementation(libs.mpandroidchart)

    // ❌ 不再需要这行，会跟 Kotlin 元数据冲突，已经删掉：
    // kapt(libs.kotlinx.metadata.jvm)
}
