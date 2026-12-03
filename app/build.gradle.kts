plugins {
    alias(libs.plugins.android.application)
    id("org.jetbrains.kotlin.plugin.compose")
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.com.google.dagger)
}

val versionMajor = 0
val versionMinor = 0
val versionPatch = 0
val versionBuild = 1

android {
    namespace = "com.nilesh.practiceapps"
    compileSdk {
        version = release(37){
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.nilesh.practiceapps"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        versionCode = versionMajor * 1000 + versionMinor * 100 + versionPatch * 10 + versionBuild
        versionName = "${versionMajor}.${versionMinor}.${versionPatch}.${versionBuild}"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.foundation.layout)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.runtime)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.androidx.ui)
    //implementation(libs.material)

    // Android Room Database Library
    implementation (libs.androidx.room.runtime.v252)
    implementation (libs.androidx.room.ktx.v252)
    implementation(libs.material)
    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)
    implementation(libs.maps.compose)
    // To use Kotlin annotation processing tool (kapt)
    ksp (libs.androidx.room.compiler.v252)

    //HILT
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    // Retrofit2 for Networking
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.conscrypt.android)
    implementation(libs.logging.interceptor)
    implementation(libs.gson)

    // Image loading for Compose
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // System splash screen (Android 12+ look, backported)
    implementation(libs.androidx.core.splashscreen)

    //Glide - non Compose
    implementation(libs.glide)
    annotationProcessor(libs.compiler)

    //For recyclerview swipe refresh
    implementation(libs.androidx.swiperefreshlayout)

    implementation(libs.androidx.constraintlayout.compose)

    //Jetpack Compose HILT
    implementation(libs.androidx.hilt.navigation.compose)

    // XML screen (Photos): fragment hosted inside Compose, RecyclerView, pull-to-refresh, ImageView loading
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.fragment.compose)
    implementation(libs.androidx.recyclerview)
    implementation(libs.coil.views)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}