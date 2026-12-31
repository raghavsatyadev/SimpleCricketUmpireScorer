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
      // Android runs the newer androidx Nav3 / Lifecycle builds; iOS stays on the
      // JetBrains multiplatform builds from commonMain.
      implementation(appkit.bundles.navigation)
      implementation(appkit.lifecycle.viewmodel.navigation3)
      // SharedContentConfig(DeferredTransitionBehavior.SeekToTarget) needs Animation 1.14.
      implementation(appkit.androidx.compose.animation)
      implementation(appkit.appkit.encrypted.database)
    }

    iosMain.dependencies { implementation(appkit.room.sqlite.bundled.mp) }

    commonMain.dependencies {
      api(appkit.appkit.diagnostics.core)
      implementation(appkit.appkit.diagnostics.ui)
      implementation(appkit.bundles.appkit.theme)
      implementation(appkit.bundles.appkit.ui)
      implementation(appkit.bundles.appkit.energy)
      implementation(appkit.appkit.onboarding)
      implementation(appkit.bundles.compose.mp)
      implementation(appkit.compose.constraint.mp)
      implementation(appkit.bundles.koin.mp)
      implementation(appkit.bundles.coil.mp)
      implementation(appkit.bundles.lifecycle.mp)
      implementation(appkit.bundles.navigation.mp)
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

// CMP 1.13 pulls androidx Compose 1.13 onto Android; keep every androidx Compose core group on the
// Android-only version so animation, foundation, runtime and ui never mix. iOS, common metadata
// and KSP configurations stay on what CMP resolves.
val composeUi: String = appkit.versions.compose.ui.get()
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
  androidRuntimeClasspath(appkit.androidx.compose.ui.tooling)
  add("kspAndroid", appkit.room3.compiler.mp)
  add("kspIosSimulatorArm64", appkit.room3.compiler.mp)
  add("kspIosArm64", appkit.room3.compiler.mp)
}
