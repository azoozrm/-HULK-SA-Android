import org.gradle.api.GradleException
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI
import java.util.zip.ZipFile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

fun String.asBuildConfigString(): String =
    "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val resellerApiUrl = "https://neo4ksa.com"
val operationsConfigUrl = "https://neo4ksa.com/hulk-operations/api/app/v1/config/"

val qualificationVersionCode = providers.gradleProperty("HULK_QUALIFICATION_VERSION_CODE")
    .orNull
    ?.trim()
    ?.takeIf(String::isNotEmpty)
    ?.toIntOrNull()
val qualificationVersionName = providers.gradleProperty("HULK_QUALIFICATION_VERSION_NAME")
    .orNull
    ?.trim()
    ?.takeIf(String::isNotEmpty)

if ((qualificationVersionCode == null) != (qualificationVersionName == null)) {
    throw GradleException(
        "Qualification version overrides must provide both HULK_QUALIFICATION_VERSION_CODE and HULK_QUALIFICATION_VERSION_NAME.",
    )
}
if (qualificationVersionCode != null && qualificationVersionCode <= 0) {
    throw GradleException("HULK_QUALIFICATION_VERSION_CODE must be a positive integer.")
}

val verifyProductionRuntimeConfig = tasks.register("verifyProductionRuntimeConfig") {
    group = "verification"
    description = "Fails release builds unless the reviewed HTTPS NEO 4K endpoints are configured."

    doLast {
        val value = resellerApiUrl.trim()
        val parsed = runCatching { URI(value) }.getOrNull()
        if (
            value.isEmpty() ||
            parsed == null ||
            !parsed.scheme.equals("https", ignoreCase = true) ||
            parsed.host.isNullOrBlank() ||
            parsed.userInfo != null ||
            parsed.query != null ||
            parsed.fragment != null
        ) {
            throw GradleException(
                "The NEO 4K reseller API must be a public HTTPS base URL without credentials, query, or fragment.",
            )
        }
        if (
            !parsed.host.equals("neo4ksa.com", ignoreCase = true) ||
            (parsed.port != -1 && parsed.port != 443) ||
            !parsed.path.isNullOrEmpty()
        ) {
            throw GradleException(
                "The NEO 4K reseller API must be the reviewed public HTTPS origin.",
            )
        }
        if (value.contains("3162356.xyz", ignoreCase = true)) {
            throw GradleException(
                "The legacy IPTV host must never be compiled as the NEO 4K reseller API.",
            )
        }

        val operationsValue = operationsConfigUrl.trim()
        val operationsParsed = runCatching { URI(operationsValue) }.getOrNull()
        if (
            operationsParsed == null ||
            !operationsParsed.scheme.equals("https", ignoreCase = true) ||
            !operationsParsed.host.equals("neo4ksa.com", ignoreCase = true) ||
            operationsParsed.userInfo != null ||
            operationsParsed.query != null ||
            operationsParsed.fragment != null ||
            operationsParsed.path != "/hulk-operations/api/app/v1/config/"
        ) {
            throw GradleException(
                "The NEO 4K Operations config endpoint must be the reviewed public HTTPS URL.",
            )
        }
    }
}

tasks.register("verifyBenchmarkBaselineProfilePackaging") {
    group = "verification"
    description = "Asserts the non-debuggable benchmark APK packages a merged baseline profile for Gate 3."

    dependsOn("assembleBenchmark")

    doLast {
        val apk = layout.buildDirectory
            .file("outputs/apk/benchmark/app-benchmark.apk")
            .get()
            .asFile
        if (!apk.isFile) {
            throw GradleException("Benchmark APK not found: ${apk.absolutePath}")
        }
        val packaged = ZipFile(apk).use { zip ->
            listOf("assets/dexopt/baseline.prof", "assets/dexopt/baseline.profm")
                .all { entry -> zip.getEntry(entry) != null }
        }
        if (!packaged) {
            throw GradleException(
                "Benchmark APK is missing the packaged baseline profile (assets/dexopt/baseline.prof).",
            )
        }
        logger.lifecycle("Baseline profile packaging verified in ${apk.name}")
    }
}

tasks.register("verifyPreviewVersionOverride") {
    group = "verification"
    description = "Fails preview builds unless both qualification version override properties are provided."

    doLast {
        val missing = buildList {
            if (qualificationVersionCode == null) add("HULK_QUALIFICATION_VERSION_CODE")
            if (qualificationVersionName == null) add("HULK_QUALIFICATION_VERSION_NAME")
        }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Preview builds must pin an explicit version and must never silently reuse the source " +
                    "Release version. Provide both Gradle properties. Missing: ${missing.joinToString(", ")}. " +
                    "Example: ./gradlew -PHULK_QUALIFICATION_VERSION_CODE=<versionCode> " +
                    "-PHULK_QUALIFICATION_VERSION_NAME=<versionName> :app:assemblePreview",
            )
        }
    }
}

tasks.configureEach {
    if (name == "preReleaseBuild" || name == "prePreviewBuild") {
        dependsOn(verifyProductionRuntimeConfig)
    }
    if (name == "prePreviewBuild") {
        dependsOn("verifyPreviewVersionOverride")
    }
}

val releaseSigningProperties = linkedMapOf(
    "HULK_RELEASE_KEYSTORE_FILE" to providers.gradleProperty("HULK_RELEASE_KEYSTORE_FILE"),
    "HULK_RELEASE_KEY_ALIAS" to providers.gradleProperty("HULK_RELEASE_KEY_ALIAS"),
    "HULK_RELEASE_STORE_PASSWORD" to providers.gradleProperty("HULK_RELEASE_STORE_PASSWORD"),
    "HULK_RELEASE_KEY_PASSWORD" to providers.gradleProperty("HULK_RELEASE_KEY_PASSWORD"),
)
val releaseSigningRequested = releaseSigningProperties.values.any { it.isPresent }
val releaseSigningConfigured = releaseSigningProperties.values.all { it.isPresent }

if (releaseSigningRequested && !releaseSigningConfigured) {
    val missing = releaseSigningProperties
        .filterValues { !it.isPresent }
        .keys
        .joinToString(", ")
    throw GradleException("Incomplete release signing configuration. Missing: $missing")
}

val releaseKeystoreFile = if (releaseSigningConfigured) {
    file(releaseSigningProperties.getValue("HULK_RELEASE_KEYSTORE_FILE").get()).also { keystore ->
        if (!keystore.isFile) {
            throw GradleException("Release keystore file does not exist: ${keystore.absolutePath}")
        }
    }
} else {
    null
}

android {
    namespace = "sa.hulksa.player"
    compileSdk = 36

    defaultConfig {
        applicationId = "sa.hulksa.player"
        minSdk = 23
        targetSdk = 36
        versionCode = 68
        versionName = "1.0.0"
        if (qualificationVersionCode != null && qualificationVersionName != null) {
            versionCode = qualificationVersionCode
            versionName = qualificationVersionName
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["clearPackageData"] = "true"

        buildConfigField("String", "RESELLER_API_URL", resellerApiUrl.asBuildConfigString())
        buildConfigField("String", "OPERATIONS_CONFIG_URL", operationsConfigUrl.asBuildConfigString())
        vectorDrawables.useSupportLibrary = true

        // Phase 3.1: preserve qualified ABIs while polishing responsive mobile UI.
        // x86 is intentionally excluded; x86_64 remains for emulators/tests.
        ndk {
            abiFilters += listOf(
                "arm64-v8a",
                "armeabi-v7a",
                "x86_64",
            )
        }
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = releaseSigningProperties.getValue("HULK_RELEASE_STORE_PASSWORD").get()
                keyAlias = releaseSigningProperties.getValue("HULK_RELEASE_KEY_ALIAS").get()
                keyPassword = releaseSigningProperties.getValue("HULK_RELEASE_KEY_PASSWORD").get()
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = true
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-beta"
        }
        release {
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        create("benchmark") {
            initWith(getByName("release"))
            applicationIdSuffix = ".benchmark"
            versionNameSuffix = ".benchmark"
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            isProfileable = true
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        // Persistent Preview: release-derived, owner daily build with its own package
        // identity and stable lab signing so repeated `adb install -r` preserves data.
        create("preview") {
            initWith(getByName("release"))
            applicationIdSuffix = ".preview"
            resValue("string", "app_name", "NEO 4K Preview")
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            optIn.add("androidx.compose.foundation.ExperimentalFoundationApi")
        }
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "META-INF/DEPENDENCIES",
        )
    }

    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.06.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.17.0")
    // Horizon Gold V6 (D-03): isolated fold/window adapter only; all screens consume the
    // safe continuous-viewport fallback when WindowLayoutInfo feature data is unavailable.
    implementation("androidx.window:window:1.5.1")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.work:work-runtime-ktx:2.11.2")
    implementation("androidx.tvprovider:tvprovider:1.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
    implementation("io.coil-kt.coil3:coil-svg:3.3.0")
    implementation("com.google.zxing:core:3.5.4")

    implementation("androidx.media3:media3-exoplayer:1.10.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.10.1")
    implementation("androidx.media3:media3-ui:1.10.1")
    // LGPL-2.1, pure-Java decode-only fallback; exposed by HULK only for audio/mpeg-L2.
    implementation("com.badlogicgames.jlayer:jlayer:1.0.2-gdx")

    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("com.squareup.okhttp3:okhttp-tls:4.12.0")
    testImplementation("org.json:json:20250517")
    androidTestImplementation("androidx.test:core-ktx:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test:rules:1.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.4.0")
    androidTestImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    androidTestUtil("androidx.test:orchestrator:1.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
