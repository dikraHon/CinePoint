import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
    }
}

val poiskkinoApiKey: String = localProperties.getProperty("POISKKINO_API_KEY")
    ?: System.getenv("POISKKINO_API_KEY")
    ?: ""

val escapedApiKey = poiskkinoApiKey.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.app.cinepoint.core.network"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        minSdk = 28
        buildConfigField("String", "POISKKINO_API_KEY", "\"$escapedApiKey\"")
        buildConfigField("String", "POISKKINO_BASE_URL", "\"https://api.poiskkino.dev/\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    api(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    api(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)
    api(libs.moshi)
    ksp(libs.moshi.kotlin.codegen)

    implementation(libs.dagger)
    ksp(libs.dagger.compiler)
}
