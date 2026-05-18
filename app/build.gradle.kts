plugins {
    id("com.android.application")
}

android {
    namespace = "id.rangganfazli.pasarjayagame"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.rangganfazli.pasarjayagame"
        minSdk = 24
        targetSdk = 35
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
        // PERBAIKAN: Ubah ke VERSION_11 agar sesuai dengan JDK terbaru Anda
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Jika Anda menggunakan Kotlin, tambahkan ini juga (opsional)
    /*
    kotlinOptions {
        jvmTarget = "11"
    }
    */
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}