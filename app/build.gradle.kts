import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Nøglen ligger uden for projektet, så den ikke forsvinder sammen med koden (laves af byg.ps1 første gang).
val signeringsmappe = File(System.getProperty("user.home"), "Benloese fugle signering")
val signering = Properties().apply {
    val fil = signeringsmappe.resolve("signering.properties")
    if (fil.exists()) fil.inputStream().use { load(it) }
}

android {
    namespace = "dk.benloesefugle"
    compileSdk = 36
    buildToolsVersion = "36.1.0"

    defaultConfig {
        applicationId = "dk.benloesefugle"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        if (signering.isNotEmpty()) create("udgivelse") {
            storeFile = signeringsmappe.resolve("benloese-fugle.p12")
            storeType = "PKCS12"
            storePassword = signering.getProperty("adgangskode")
            keyAlias = signering.getProperty("alias")
            keyPassword = storePassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("udgivelse")
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxParallelForks = 3
            it.maxHeapSize = "1g"
            it.systemProperty("skaermbilleder", layout.buildDirectory.dir("skaermbilleder").get().asFile.path)
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.12.00"))
    implementation("androidx.activity:activity-compose:1.12.1")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    testImplementation("junit:junit:4.13.2")
    testImplementation(platform("androidx.compose:compose-bom:2025.12.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("org.robolectric:robolectric:4.18.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
