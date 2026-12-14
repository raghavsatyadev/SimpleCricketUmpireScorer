plugins {
  alias(libs.plugins.android.test)
  alias(libs.plugins.baselineprofile)
}

kotlin { jvmToolchain(21) }

android {
  namespace = "${libs.versions.nameSpace.get()}.baselineprofile"
  compileSdk { version = release(libs.versions.compileSdk.get().toInt()) { minorApiLevel = 2 } }
  buildToolsVersion = libs.versions.buildTools.get()

  defaultConfig {
    // Profiles are generated on API 30+ devices; the app itself still supports minSdk 26.
    minSdk = 30
    targetSdk = libs.versions.targetSdk.get().toInt()
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    // Profile generation on the emulator is fine; only timing numbers are unreliable there.
    testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] =
      "EMULATOR,LOW-BATTERY,NOT-PROFILEABLE"
  }

  targetProjectPath = ":androidCMP"

  flavorDimensions += "isPlayStoreVersion"
  productFlavors {
    create("Prod") { dimension = "isPlayStoreVersion" }
    create("Git") { dimension = "isPlayStoreVersion" }
    create("Dev") { dimension = "isPlayStoreVersion" }
  }

  // Gradle Managed Device used by CI (no physical device or hand-started emulator needed).
  testOptions.managedDevices.localDevices {
    create("pixel6Api34") {
      device = "Pixel 6"
      apiLevel = 34
      systemImageSource = "aosp"
    }
  }
}

baselineProfile {
  managedDevices += "pixel6Api34"
  useConnectedDevices = false
}

dependencies {
  implementation(libs.androidx.junit)
  implementation(libs.androidx.test.core)
  implementation(libs.androidx.uiautomator)
  implementation(libs.androidx.benchmark.macro.junit4)
}

androidComponents {
  onVariants { v ->
    val artifactsLoader = v.artifacts.getBuiltArtifactsLoader()
    val targetAppIdProvider =
      v.testedApks.map { testedApk -> artifactsLoader.load(testedApk)?.applicationId ?: "" }
    v.instrumentationRunnerArguments.put("targetAppId", targetAppIdProvider)
  }
}
