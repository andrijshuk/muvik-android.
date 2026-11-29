plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.muvik.aac"
 compileSdk=35
 defaultConfig { applicationId="com.muvik.aac.v29"; minSdk=23; targetSdk=35; versionCode=11; versionName="2.9" }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}