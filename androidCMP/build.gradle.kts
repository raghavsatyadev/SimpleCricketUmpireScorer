import java.util.Properties

plugins {
  alias(appkit.plugins.android.application)
  alias(appkit.plugins.baselineprofile)
  alias(appkit.plugins.compose.multiplatform)
  alias(appkit.plugins.compose.compiler)
  alias(appkit.plugins.kotlin.serialization)
  alias(appkit.plugins.ksp)
}

// Compose HotSwan hot reload is opt-in (-Photswan=true), matching sibling apps.
if (providers.gradleProperty("hotswan").orNull == "true") {
  apply(plugin = "com.github.skydoves.compose.hotswan.compiler")
}

kotlin { jvmToolchain(21) }

val secretProps =
  Properties().apply {
    rootProject.file("secret.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
  }

// One APK per ABI. Off for app bundles (Play splits those itself); -PenableAbiSplits overrides.
val enableAbiSplits =
  providers
    .gradleProperty("enableAbiSplits")
    .map { it.toBoolean() }
    .orElse(gradle.startParameter.taskNames.none { it.contains("bundle", ignoreCase = true) })
    .get()

android {
  signingConfigs {
    create("release") {
      secretProps.getProperty("storeFile")?.let { storeFile = rootProject.file("app/$it") }
      storePassword = secretProps.getProperty("storePassword")
      keyAlias = secretProps.getProperty("keyAlias")
      keyPassword = secretProps.getProperty("keyPassword")
    }
  }
  buildTypes {
    getByName("release") {
      signingConfig = signingConfigs.getByName("release")
      isMinifyEnabled = true
      isShrinkResources = true
      vcsInfo { include = false }
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  androidResources { localeFilters += listOf("en") }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = false
  }
  namespace = libs.versions.nameSpace.get()
  compileSdk { version = release(libs.versions.compileSdk.get().toInt()) { minorApiLevel = 2 } }
  buildToolsVersion = libs.versions.buildTools.get()

  defaultConfig {
    minSdk = libs.versions.minSdk.get().toInt()
    targetSdk = libs.versions.targetSdk.get().toInt()
    versionCode = libs.versions.versionCode.get().toInt()
    versionName = libs.versions.versionName.get()

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }
  flavorDimensions += "isPlayStoreVersion"
  productFlavors {
    create("Prod") {
      dimension = "isPlayStoreVersion"
      applicationId = libs.versions.appIdProd.get()
      resValue("string", "app_name", libs.versions.releaseAppName.get())
    }
    // Same app as Prod, distributed through GitHub releases: it updates itself from there.
    create("Git") {
      dimension = "isPlayStoreVersion"
      applicationId = libs.versions.appIdProd.get()
      resValue("string", "app_name", libs.versions.releaseAppName.get())
    }
    create("Dev") {
      dimension = "isPlayStoreVersion"
      applicationId = "${libs.versions.appIdProd.get()}.debug"
      resValue("string", "app_name", "${libs.versions.releaseAppName.get()} [D]")
    }
  }
  buildFeatures {
    buildConfig = true
    resValues = true
  }
  packaging {
    resources {
      excludes +=
        listOf(
          "/META-INF/{AL2.0,LGPL2.1}",
          "DebugProbesKt.bin",
          "kotlin-tooling-metadata.json",
          "META-INF/native-image/**",
          "META-INF/third_party_licenses/**",
        )
    }
  }
  splits {
    abi {
      isEnable = enableAbiSplits
      reset()
      if (enableAbiSplits) {
        include("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
        isUniversalApk = false
      }
    }
  }
}

androidComponents {
  beforeVariants { variant ->
    if (
      (variant.flavorName == "Dev" && variant.buildType != "debug") ||
        (variant.flavorName in setOf("Prod", "Git") && variant.buildType == "debug")
    ) {
      variant.enable = false
    }
  }
}

baselineProfile {
  automaticGenerationDuringBuild = false
  saveInSrc = true
  mergeIntoMain = true
  dexLayoutOptimization = true
}

// Keep every androidx Compose core group on one version: CMP 1.13 drags in 1.13 artifacts, and
// mixed Compose versions crash R8 builds at runtime. This module is Android-only, so align all.
val composeUi: String = appkit.versions.compose.ui.get()
val alignedComposeGroups =
  setOf(
    "androidx.compose.animation",
    "androidx.compose.foundation",
    "androidx.compose.runtime",
    "androidx.compose.ui",
  )

configurations.configureEach {
  resolutionStrategy.eachDependency {
    val alignRipple =
      requested.group == "androidx.compose.material" && requested.name.startsWith("material-ripple")
    if (requested.group in alignedComposeGroups || alignRipple) {
      useVersion(composeUi)
      because("one androidx Compose version on Android")
    }
  }
}

dependencies {
  implementation(projects.composeApp)
  implementation(appkit.androidx.profileinstaller)
  "baselineProfile"(project(":baselineprofile"))
  implementation(appkit.androidx.splashscreen)
  implementation(appkit.androidx.compose.ui.tooling.preview)
  implementation(appkit.androidx.activity.compose)
  implementation(appkit.bundles.koin)
  implementation(appkit.koin.core)
  implementation(appkit.koin.compose.mp)
  implementation(appkit.koin.compose.viewmodel.mp)
  // Keep androidx Compose foundation on the same version as ui.
  implementation(appkit.androidx.compose.ui)
  implementation(appkit.androidx.compose.foundation)
  implementation(appkit.compose.material3)
  implementation(appkit.kotlinx.serialization.json)
  implementation(appkit.bundles.appkit.updater.play.clean)
  // The installer (REQUEST_INSTALL_PACKAGES) only in the Dev and Git flavors, never Prod.
  "DevImplementation"(appkit.appkit.updater.android.installer)
  "GitImplementation"(appkit.appkit.updater.android.installer)
  debugImplementation(appkit.androidx.compose.ui.tooling)
}
