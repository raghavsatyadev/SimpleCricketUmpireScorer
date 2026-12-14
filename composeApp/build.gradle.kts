import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.kotlin.multiplatform.library)
  alias(libs.plugins.compose.multiplatform)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.room3)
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
      implementation(libs.compose.ui.preview)
      implementation(libs.compose.activity)
      // Android runs the newer androidx Nav3 / Lifecycle builds; iOS stays on the
      // JetBrains multiplatform builds from commonMain.
      implementation(libs.navigation3.ui)
      implementation(libs.navigation3.runtime)
      implementation(libs.lifecycle.viewmodel.navigation3)
      // SharedContentConfig(DeferredTransitionBehavior.SeekToTarget) needs Animation 1.14.
      implementation(libs.compose.ui.animation)
    }

    commonMain.dependencies {
      api(appkit.appkit.diagnostics.core)
      implementation(appkit.appkit.diagnostics.ui)
      implementation(appkit.bundles.appkit.theme)
      implementation(appkit.bundles.appkit.ui)
      implementation(libs.bundles.compose.mp)
      implementation(libs.bundles.koin.mp)
      implementation(libs.bundles.coil.mp)
      implementation(libs.bundles.lifecycle.mp)
      implementation(libs.bundles.navigation.mp)
      implementation(libs.bundles.room.mp)
      implementation(libs.kotlinx.serialization.json)
      implementation(libs.kotlinx.datetime)
    }
  }

  compilerOptions {
    freeCompilerArgs.add("-Xexpect-actual-classes")
    optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
  }
}

// CMP 1.13 pulls androidx Compose 1.13 onto Android; keep every androidx Compose core group on the
// Android-only version so animation, foundation, runtime and ui never mix. iOS, common metadata
// and KSP configurations stay on what CMP resolves.
val composeUi: String = libs.versions.compose.ui.get()
val alignedComposeGroups =
  setOf(
    "androidx.compose.animation",
    "androidx.compose.foundation",
    "androidx.compose.runtime",
    "androidx.compose.ui",
  )

configurations
  .matching { it.name.startsWith("android", ignoreCase = true) }
  .configureEach {
    resolutionStrategy.eachDependency {
      val alignRipple =
        requested.group == "androidx.compose.material" &&
          requested.name.startsWith("material-ripple")
      if (requested.group in alignedComposeGroups || alignRipple) {
        useVersion(composeUi)
        because("one androidx Compose version on Android")
      }
    }
  }

dependencies {
  androidRuntimeClasspath(libs.compose.ui.tooling)
  add("kspAndroid", libs.room3.compiler.mp)
  add("kspIosSimulatorArm64", libs.room3.compiler.mp)
  add("kspIosArm64", libs.room3.compiler.mp)
}
