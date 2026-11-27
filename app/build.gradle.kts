plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.nutriscan"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.nutriscan"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Add the ZXing Android Embedded library for scanning
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Networking Library (Retrofit)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    
    // JSON Converter (GSON) to automatically parse the API response into Java objects
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Room Persistence Library
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    annotationProcessor("androidx.room:room-compiler:$room_version")
}