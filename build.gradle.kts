plugins {
    alias(libs.plugins.android.application) apply false
    // AGP 9 は Kotlin を内蔵しているため、この2つは使う Kotlin の版を決めるためだけに読み込む
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
