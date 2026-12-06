import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.perutours"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.perutours"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Exportar esquema de base de datos Room
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }

        // Clave de la API externa de Geoapify.
        // Se lee de local.properties (ignorado por git) y se inyecta en
        // BuildConfig.GEOAPIFY_API_KEY: la clave jamás se commitea.
        val geoapifyApiKey = Properties().apply {
            val propertiesFile = rootProject.file("local.properties")
            if (propertiesFile.exists()) {
                propertiesFile.inputStream().use { stream -> load(stream) }
            }
        }.getProperty("GEOAPIFY_API_KEY", "")

        buildConfigField("String", "GEOAPIFY_API_KEY", "\"$geoapifyApiKey\"")

        // HU10: clave de la API de Gemini para las recomendaciones.
        // Mismo patrón que GEOAPIFY_API_KEY: se lee de local.properties
        // (ignorado por git) y jamás se escribe en el código fuente.
        val geminiApiKey = Properties().apply {
            val propertiesFile = rootProject.file("local.properties")
            if (propertiesFile.exists()) {
                propertiesFile.inputStream().use { stream -> load(stream) }
            }
        }.getProperty("GEMINI_API_KEY", "")

        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // El bundle de Play usa Firebase AI Logic sin distribuir una clave REST privada.
            buildConfigField("String", "GEMINI_API_KEY", "\"\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.applicationId.set("pe.perutours.smarttravel")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.javax.inject)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.ai)
    implementation(libs.firebase.app.check.play.integrity)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.analytics)
    implementation("com.google.firebase:firebase-messaging-ktx:24.1.0")

    implementation(libs.coil.compose)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.google.play.services.location)
    implementation(libs.mpandroidchart)
    implementation(libs.tehrasCharts)
    implementation(libs.vico.core)
    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)

    // Tests
    testImplementation(libs.junit)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    testImplementation("androidx.work:work-testing:2.9.1")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Retrofit + OkHttp + Gson (Criterio 1: API externa y Caché)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Room SQLite (Criterio 3: Persistencia offline sin duplicados)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Koin: Inyección de dependencias
    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    // WorkManager (HU07: Sincronización diferida offline de comprobantes de pago)
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}
