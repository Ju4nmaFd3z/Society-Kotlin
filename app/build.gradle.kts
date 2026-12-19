plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Activa el plugin del compilador que genera el código de @Serializable
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp) // Sobre hilt
    alias(libs.plugins.hilt) // Dagger sobre hilt
}

android {
    namespace = "com.alanturing.society"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.alanturing.society"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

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
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose) // collectAsStateWithLifecycle
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.coil.compose) // Dependencia de coil para mostrar imágenes de internet.
    implementation(libs.androidx.navigation.compose) // Navigation compose
    implementation(libs.kotlinx.serialization.json) // Formato JSON, Navigation lo utiliza para guardar datos de rutas
    implementation(libs.hilt.android) // hilt
    ksp(libs.hilt.compiler) // hilt
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.retrofit) // Llamadas a la API
    implementation(libs.retrofit.converter.gson) // JSON a clases de Kotlin con Gson
    implementation(libs.androidx.datastore.preferences) // DataStore: guarda los tokens
    implementation(libs.okhttp) // Cliente HTTP con el AuthInterceptor
    implementation(libs.androidx.credentials) // Credential Manager: correo y contraseña guardados en el sistema
    implementation(libs.androidx.credentials.play.services.auth) // Credential Manager en Android 13 o menos
    implementation(libs.androidx.room.runtime) // Room: favoritos guardados en el móvil
    implementation(libs.androidx.room.ktx) // Flow y corrutinas en los DAO
    ksp(libs.androidx.room.compiler) // Genera el código de los DAO y la base de datos
}