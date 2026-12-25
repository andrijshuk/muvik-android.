plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.muvik.aac"
 compileSdk=35
 defaultConfig { applicationId="com.muvik.aac.v220"; minSdk=23; targetSdk=35; versionCode=24; versionName="1.1" }
 signingConfigs {
  create("release") {
   storeFile = file(System.getenv("MUVIK_KEYSTORE_PATH") ?: "release.keystore")
   storePassword = System.getenv("MUVIK_STORE_PASSWORD")
   keyAlias = System.getenv("MUVIK_KEY_ALIAS")
   keyPassword = System.getenv("MUVIK_KEY_PASSWORD")
  }
 }
 buildTypes {
  getByName("release") {
   signingConfig = signingConfigs.getByName("release")
   isMinifyEnabled = false
  }
 }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
