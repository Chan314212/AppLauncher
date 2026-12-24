pluginManagement {
	repositories {
		maven("https://maven.aliyun.com/repository/gradle-plugin")
		maven("https://maven.aliyun.com/repository/google")
		maven("https://maven.aliyun.com/repository/central")
		google()
		mavenCentral()
		gradlePluginPortal()
	}
}

rootProject.name = "AppLauncher"
include(":app")
