import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    jacoco
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.reader(Charsets.UTF_8)?.use { load(it) }
}
val mapTilerKey: String = localProperties.getProperty("maptiler.api_key") ?: ""

fun String.escapeForBuildConfig(): String =
    replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "ao.ridehailing.passenger"
    compileSdk = 35

    defaultConfig {
        applicationId = "ao.ridehailing.passenger"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "MAPTILER_API_KEY", "\"${mapTilerKey.escapeForBuildConfig()}\"")
        val baseUrl = providers.gradleProperty("BASE_URL").get()
        val backendUrl = providers.gradleProperty("BACKEND_BASE_URL").get()
        val mqttUrl = providers.gradleProperty("MQTT_URL").get()
        val mqttUser = providers.gradleProperty("MQTT_USERNAME").get()
        val mqttPassword = providers.gradleProperty("MQTT_PASSWORD").get()
        val mqttPin = providers.gradleProperty("MQTT_CERT_PIN").get()
        val apiPin = providers.gradleProperty("API_CERT_PIN").get()
        val useMock = providers.gradleProperty("USE_MOCK_API").get()
        val stripeKey = providers.gradleProperty("STRIPE_PUBLISHABLE_KEY").get()
        val mapsKey = providers.gradleProperty("MAPS_API_KEY").orElse("")
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
        buildConfigField("String", "BACKEND_BASE_URL", "\"$backendUrl\"")
        buildConfigField("String", "MQTT_URL", "\"$mqttUrl\"")
        buildConfigField("String", "MQTT_USERNAME", "\"$mqttUser\"")
        buildConfigField("String", "MQTT_PASSWORD", "\"$mqttPassword\"")
        buildConfigField("String", "MQTT_CERT_PIN", "\"$mqttPin\"")
        buildConfigField("String", "API_CERT_PIN", "\"$apiPin\"")
        buildConfigField("Boolean", "USE_MOCK_API", useMock)
        buildConfigField("String", "STRIPE_PUBLISHABLE_KEY", "\"$stripeKey\"")
        buildConfigField("String", "MAPS_API_KEY", "\"$mapsKey\"")
        buildConfigField("boolean", "DEV_BYPASS_LOGIN", "true")
        buildConfigField("String", "DEV_PASSENGER_ID", "\"P-DEV-001\"")
        buildConfigField("String", "DEV_PASSENGER_NAME", "\"Dev Passenger\"")
        manifestPlaceholders["MAPS_API_KEY"] = mapsKey
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            buildConfigField("boolean", "DEV_BYPASS_LOGIN", "false")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,INDEX.LIST}"
            excludes += "META-INF/io.netty.versions.properties"
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.all { test ->
            test.useJUnitPlatform()
        }
    }

    lint {
        abortOnError = true
        warningsAsErrors = false
    }
}

afterEvaluate {
    tasks.named("test") {
        dependsOn("testReleaseUnitTest")
    }
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val excludes = listOf(
        "**/R.class",
        "**/R\$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*",
        "**/*_Factory*",
        "**/*JsonAdapter*",
        "**/*Module*",
        "**/Hilt_*",
    )
    val kotlinClasses = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) { exclude(excludes) }
    classDirectories.setFrom(kotlinClasses)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"),
    )
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons)

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.retrofit)
    implementation(libs.retrofit.moshi)
    implementation(libs.okhttp)
    implementation(libs.moshi)
    ksp(libs.moshi.codegen)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.webrtc)
    implementation(libs.hivemq)
    implementation(libs.stripe)
    implementation(libs.play.location)
    implementation(libs.maplibre)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.turbine)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.mockwebserver)
    testRuntimeOnly(libs.junit.platform.launcher)
}
