plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.muvik.aac"
 compileSdk=35
 defaultConfig {
  applicationId="com.muvik.aac.migration"
  minSdk=23
  targetSdk=35
  versionCode=(project.findProperty("MUVIK_VERSION_CODE") as String?)?.toInt() ?: 24
  versionName="1.2"
 }
 signingConfigs {
  create("release") {
   val ksPath = System.getenv("MUVIK_KEYSTORE_PATH")
   storeFile = if (ksPath.isNullOrBlank()) null else file(ksPath)
   storePassword = System.getenv("MUVIK_STORE_PASSWORD")
   keyAlias = System.getenv("MUVIK_KEY_ALIAS")
   keyPassword = System.getenv("MUVIK_KEY_PASSWORD")
  }
 }
 buildTypes {
  getByName("release") {
   isMinifyEnabled = false
   signingConfig = signingConfigs.getByName("release")
  }
 }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
