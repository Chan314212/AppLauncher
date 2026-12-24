buildscript {
	repositories {
		maven("https://maven.aliyun.com/repository/google")
		maven("https://maven.aliyun.com/repository/central")
		google()
		mavenCentral()
	}
	dependencies {
		classpath("com.android.tools.build:gradle:8.13.2")
		classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.0")
	}
}

allprojects {
	repositories {
		maven("https://maven.aliyun.com/repository/google")
		maven("https://maven.aliyun.com/repository/central")
		google()
		mavenCentral()
	}
}
