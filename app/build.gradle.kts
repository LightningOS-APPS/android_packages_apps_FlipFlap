// LightningOS: Gradle build for testing on any phone. FlipFlap normally needs a ROM that
// sends flip-cover events and LineageOS-only libraries; this build swaps those for small
// stand-ins (app/stubs) and opens a preview screen (app/preview) that shows each cover
// style and fakes calls, alarms and notifications. The ROM still builds from Android.bp.
plugins {
    alias(libs.plugins.android.application)
}

val srcManifest = rootProject.file("AndroidManifest.xml")
val devManifest = file("build-manifest/AndroidManifest.xml")
devManifest.parentFile.mkdirs()
devManifest.writeText(
    srcManifest.readText()
        .replace(Regex("\\s+package=\"[^\"]+\""), "")
        .replace(Regex("\\s+android:sharedUserId=\"[^\"]+\""), "")
        // the settings screen only switches on after a cover closes; show it in test builds
        .replace("android:enabled=\"false\"", "android:enabled=\"true\"")
        .replace("</application>", """
        <activity
            android:name=".PreviewActivity"
            android:exported="true"
            android:label="FlipFlap preview"
            android:theme="@style/Theme.SubSettingsBase.Expressive">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity android:name=".CrashActivity" android:process=":crash"
            android:exported="false" android:theme="@android:style/Theme.Material.NoActionBar" />
    </application>""")
)

android {
    namespace = "org.lineageos.flipflap"
    compileSdk = 36
    defaultConfig {
        applicationId = "org.lineageos.flipflap"
        minSdk = 31
        targetSdk = 35
        versionCode = 2
        versionName = "1.0-lightning"
    }
    buildTypes {
        getByName("debug") { applicationIdSuffix = ".dev" }
    }
    sourceSets.getByName("main") {
        java.srcDir("../src")
        java.srcDir("stubs")
        java.srcDir("preview")
        res.srcDir("../res")
        manifest.srcFile(devManifest)
    }
    // preview-res overrides a few ROM values (debug wins over main)
    sourceSets.getByName("debug") {
        res.srcDir("preview-res")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        abortOnError = false
    }
}

dependencies {
    // line up the Kotlin libraries the AndroidX libraries pull in (avoids duplicate classes)
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
    implementation("androidx.core:core:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.preference:preference:1.2.1")
    implementation("com.google.android.material:material:1.12.0")
}
