import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

// =========================================================================
// Dynamic Version Management (GitHub Actions / Tag / Local Dev Fallbacks)
// =========================================================================
val isOfficialRelease: Boolean =
  (project.findProperty("OFFICIAL_RELEASE") as? String)?.equals("true", ignoreCase = true) == true

val rawVersionName: String? =
  (project.findProperty("VERSION_NAME") as? String)?.trim()?.takeIf { it.isNotEmpty() }
val rawVersionCode: String? =
  (project.findProperty("VERSION_CODE") as? String)?.trim()?.takeIf { it.isNotEmpty() }

if (isOfficialRelease) {
  if (rawVersionName.isNullOrBlank()) {
    throw GradleException(
      "OFFICIAL_RELEASE=true requires a non-empty -PVERSION_NAME property (e.g. -PVERSION_NAME=1.0.0)."
    )
  }
  val semverRegex = Regex("""^\d+\.\d+\.\d+([-.][A-Za-z0-9.]+)?$""")
  if (!semverRegex.matches(rawVersionName)) {
    throw GradleException(
      "Invalid VERSION_NAME '$rawVersionName'. Expected semantic version like 1.0.0 or 1.2.0-beta.1."
    )
  }
  val parsedCode = rawVersionCode?.toIntOrNull()
  if (parsedCode == null || parsedCode <= 0) {
    throw GradleException(
      "OFFICIAL_RELEASE=true requires a positive integer -PVERSION_CODE property (got '$rawVersionCode')."
    )
  }
}

val resolvedVersionName: String = rawVersionName ?: "1.0.0-dev"
val resolvedVersionCode: Int = (rawVersionCode?.toIntOrNull()?.takeIf { it > 0 }) ?: 1

val buildTimestampUtc: String =
  SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'").apply {
    timeZone = TimeZone.getTimeZone("UTC")
  }.format(Date())

val enableAbiSplits: Boolean =
  isOfficialRelease ||
    (project.findProperty("ENABLE_ABI_SPLITS") as? String)?.equals("true", ignoreCase = true) == true

// Resolve signing env vars (supports both AI Studio and GitHub Actions naming)
val releaseKeystorePath: String =
  System.getenv("KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
    ?: "${rootDir}/my-upload-key.jks"
val releaseStorePassword: String? =
  System.getenv("KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
    ?: System.getenv("STORE_PASSWORD")?.takeIf { it.isNotBlank() }
val releaseKeyAlias: String =
  System.getenv("KEY_ALIAS")?.takeIf { it.isNotBlank() }
    ?: "upload"
val releaseKeyPassword: String? =
  System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() }

if (isOfficialRelease) {
  if (!file(releaseKeystorePath).exists()) {
    throw GradleException(
      "Official release keystore not found at '$releaseKeystorePath'. Provide KEYSTORE_BASE64 secret in GitHub Actions."
    )
  }
  if (releaseStorePassword.isNullOrBlank() || releaseKeyPassword.isNullOrBlank()) {
    throw GradleException(
      "Official release requires KEYSTORE_PASSWORD (or STORE_PASSWORD) and KEY_PASSWORD secrets."
    )
  }
}

android {
  namespace = "com.novanex.novaui"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.novanex.novaui"
    minSdk = 26
    targetSdk = 36
    versionCode = resolvedVersionCode
    versionName = resolvedVersionName

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    buildConfigField("String", "BUILD_TIME_UTC", "\"$buildTimestampUtc\"")
    buildConfigField("String", "DEVELOPER_BRAND", "\"NOVANEX\"")
    buildConfigField("String", "APP_TAGLINE", "\"Beyond the Ordinary.\"")
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio as well as GitHub Actions release signing.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = releaseStorePassword
      keyAlias = releaseKeyAlias
      keyPassword = releaseKeyPassword
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  // ABI Split configuration for release APKs:
  // Generates armeabi-v7a (32-bit ARM), arm64-v8a (64-bit ARM), and universal APK.
  // Note: AGP automatically ignores splits.abi when running bundleRelease (single AAB).
  splits {
    abi {
      isEnable = enableAbiSplits
      reset()
      include("armeabi-v7a", "arm64-v8a")
      isUniversalApk = true
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  testOptions {
    unitTests {
      isIncludeAndroidResources = true
    }
  }

  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices {
  missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)

  // Unused template dependencies commented out to keep APK lightweight and local-first:
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.retrofit)

  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)

  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)

  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)

  "ksp"(libs.androidx.room.compiler)
}
