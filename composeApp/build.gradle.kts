import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(appkit.plugins.kotlin.multiplatform)
  alias(appkit.plugins.kotlin.multiplatform.library)
  alias(appkit.plugins.compose.multiplatform)
  alias(appkit.plugins.compose.compiler)
  alias(appkit.plugins.kotlin.serialization)
  alias(appkit.plugins.ksp)
  alias(appkit.plugins.room3)
}

room3 { schemaDirectory("$projectDir/schemas") }

kotlin {
  android {
    namespace = libs.versions.sharedAndroidId.get()
    compileSdk { version = release(libs.versions.compileSdk.get().toInt()) { minorApiLevel = 2 } }
    minSdk = libs.versions.minSdk.get().toInt()
    androidResources.enable = true
    compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
  }

  listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
    iosTarget.binaries.framework {
      baseName = "SCUSLib"
      isStatic = true
    }
  }

  sourceSets {
    androidMain.dependencies {
      implementation(appkit.androidx.compose.ui.tooling.preview)
      implementation(appkit.androidx.activity.compose)
      implementation(appkit.androidx.navigation.compose)
    }

    iosMain.dependencies {
      implementation(appkit.navigation.compose.mp)
      implementation(appkit.room.sqlite.bundled.mp)
    }

    commonMain.dependencies {
      api(appkit.appkit.diagnostics.core)
      implementation(appkit.appkit.diagnostics.ui)
      implementation(appkit.bundles.appkit.theme)
      implementation(appkit.bundles.appkit.ui)
      implementation(appkit.bundles.appkit.energy)
      implementation(appkit.bundles.appkit.updater.play.clean)
      implementation(appkit.appkit.onboarding)
      implementation(appkit.appkit.encrypted.database)
      implementation(appkit.bundles.compose.mp)
      implementation(appkit.compose.constraint.mp)
      implementation(appkit.bundles.koin.mp)
      implementation(appkit.bundles.coil.mp)
      implementation(appkit.bundles.lifecycle.mp)
      implementation(appkit.room3.runtime.mp)
      implementation(appkit.kotlinx.serialization.json)
      implementation(appkit.kotlinx.datetime)
    }
  }

  compilerOptions {
    freeCompilerArgs.add("-Xexpect-actual-classes")
    optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
  }
}

dependencies {
  androidRuntimeClasspath(appkit.androidx.compose.ui.tooling)
  add("kspAndroid", appkit.room3.compiler.mp)
  add("kspIosSimulatorArm64", appkit.room3.compiler.mp)
  add("kspIosArm64", appkit.room3.compiler.mp)
}
