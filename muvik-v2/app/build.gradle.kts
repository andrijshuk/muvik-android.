plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.muvik.aac"
 compileSdk=35
 defaultConfig { applicationId="com.muvik.aac.v219"; minSdk=23; targetSdk=35; versionCode=21; versionName="2.19" }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
