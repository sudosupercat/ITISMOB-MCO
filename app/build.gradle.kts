plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.itismob.s03.group5.cinemoto"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.itismob.s03.group5.cinemoto"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // Import the Firebase BoM (Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:33.9.0"))
    // Firestore Dependency
    implementation("com.google.firebase:firebase-firestore")


    // Maps
    implementation("com.google.android.gms:play-services-maps:20.1.0")
    // Location Services
    implementation("com.google.android.gms:play-services-location:21.4.0")

    // Load Images from the internet (movie posters)
    implementation("com.github.bumptech.glide:glide:5.0.10")
}