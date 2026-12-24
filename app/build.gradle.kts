plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// 署名の鍵は GitHub の Secrets から渡す（リポジトリには入れない）
val sharedKeystore: String? = System.getenv("KASHIKARI_KEYSTORE")
val sharedKeystorePassword: String? = System.getenv("KASHIKARI_KEYSTORE_PASSWORD")

android {
    namespace = "com.telog1204.kashikari"
    // Compose 1.13 は API 37.1 以上でのコンパイルが必要
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.telog1204.kashikari"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        if (sharedKeystore != null) {
            create("shared") {
                storeFile = file(sharedKeystore)
                storePassword = sharedKeystorePassword
                keyAlias = "kashikari"
                keyPassword = sharedKeystorePassword
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (sharedKeystore != null) {
                signingConfig = signingConfigs.getByName("shared")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // 設定の保存
    implementation(libs.androidx.datastore.preferences)

    // ウィジェット
    implementation(libs.androidx.glance.appwidget)

    // 設定画面のボタンの並べ替え（ドラッグ）
    implementation(libs.reorderable)

    testImplementation(libs.junit)
}
