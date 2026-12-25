plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.muvik.aac"
 compileSdk=35
 defaultConfig {
  applicationId="com.muvik.aac.migration"
  minSdk=23
  targetSdk=35
  versionCode=(project.findProperty("MUVIK_VERSION_CODE") as String?)?.toInt() ?: 24
  versionName="1.1"
 }
 buildTypes {
  getByName("release") { isMinifyEnabled = false }
 }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
