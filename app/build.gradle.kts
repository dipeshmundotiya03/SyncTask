
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.synctask"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.synctask"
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
    kotlinOptions {
        jvmTarget = "1.8"
    }
    // Enable View Binding
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    // Standard AndroidX libraries
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Material Design components for modern UI elements
    implementation("com.google.android.material:material:1.11.0")

    // Firebase Bill of Materials (BoM) - manages versions for all Firebase libraries
    implementation(platform("com.google.firebase:firebase-bom:32.7.4"))

    // Firebase Authentication for user login/signup
    implementation("com.google.firebase:firebase-auth-ktx")

    // Cloud Firestore for structured data (user profiles, lists, tasks)
    implementation("com.google.firebase:firebase-firestore-ktx")

    // Firebase Realtime Database for live presence status
    implementation("com.google.firebase:firebase-database-ktx")

    // Testing libraries
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}