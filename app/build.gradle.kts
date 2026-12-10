import java.io.File

// リリース時は CI から -PappVersionName=v1.2.3 を渡す（タグ名）。versionCode はそこから算出
val releaseVersionName = (project.findProperty("appVersionName") as? String)?.takeIf { it.isNotBlank() }

fun versionCodeOf(versionName: String): Int {
    val parts = versionName.removePrefix("v").split(".").map { it.toInt() }
    require(parts.size == 3 && parts.all { it in 0..99 }) {
        "appVersionName は v<major>.<minor>.<patch>（各0〜99）形式で指定: $versionName"
    }
    // 旧リポジトリで v1.3.0（versionCode 10300）まで配布済み。新リポジトリで v1.0.0 から数え直しても
    // 既存端末に上書きインストールできるよう、versionCode には 100000 を足して常に旧版より大きくする
    return 100000 + parts[0] * 10000 + parts[1] * 100 + parts[2]
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}


android {
    namespace = "com.bix.bixcalculator"
    compileSdk = 36

    // 署名鍵は GitHub 配布用（bix_calc_github.jks）を使い続ける。鍵が変わると端末で上書き更新できない。
    // CI は Secrets から BIX_KEYSTORE_FILE などを渡す。ローカルで署名する場合は
    // ~/.gradle/gradle.properties に同じ名前で設定する（未設定ならリリースビルドは署名なしになる）
    val releaseKeystoreFile = project.findProperty("BIX_KEYSTORE_FILE") as? String
    signingConfigs {
        if (releaseKeystoreFile != null) {
            create("release") {
                storeFile = File(releaseKeystoreFile)
                storePassword = project.findProperty("BIX_KEYSTORE_PASSWORD") as? String
                keyAlias = project.findProperty("BIX_KEY_ALIAS") as? String
                keyPassword = project.findProperty("BIX_KEY_PASSWORD") as? String
            }
        }
    }

    defaultConfig {
        applicationId = "com.bix.bixcalculator"
        minSdk = 24
        targetSdk = 36
        versionCode = releaseVersionName?.let(::versionCodeOf) ?: 24
        versionName = releaseVersionName ?: "v1.0"

        // アップデート確認先（このリポジトリの GitHub Releases）
        val updateRepo = project.properties["UPDATE_REPO"] as? String
            ?: "dkt-nocryne/enchou-kakunin-kun"
        buildConfigField("String", "UPDATE_REPO", "\"$updateRepo\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.compose.material.icons.extended)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
