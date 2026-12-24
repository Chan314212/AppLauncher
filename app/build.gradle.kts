import java.io.FileInputStream
import java.util.Properties

plugins {
	kotlin("android")
	id("com.android.application")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
	keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
	namespace = "com.huey.applauncher"
	compileSdk = 36

	defaultConfig {
		applicationId = "com.huey.applauncher"
		minSdk = 26
		targetSdk = 36
		versionCode = 3
		versionName = "1.2"
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_21
		targetCompatibility = JavaVersion.VERSION_21
	}

	signingConfigs {
		create("release") {
			if (keystoreProperties.isNotEmpty()) {
				keyAlias = keystoreProperties.getProperty("keyAlias")
				keyPassword = keystoreProperties.getProperty("keyPassword")
				storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
				storePassword = keystoreProperties.getProperty("storePassword")
			}
		}
	}

	buildTypes {
		getByName("release") {
			isMinifyEnabled = false
			if (keystoreProperties.isNotEmpty()) {
				signingConfig = signingConfigs.getByName("release")
			}
		}
	}

	applicationVariants.all {
		outputs.all {
			val impl = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
			impl.outputFileName = "AppLauncher_v${defaultConfig.versionName}.apk"
		}
	}
}

kotlin {
	compilerOptions {
		jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
	}
}
