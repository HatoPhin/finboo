import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.finboo.kpvxmq"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "3.0"
    }

    signingConfigs {
        maybeCreate("release").apply {
            if (storeFile == null) {
                val releaseProps = Properties().apply {
                    listOf("keystore.properties", "signing.properties", "release.properties").forEach { name ->
                        val f = rootProject.file(name)
                        if (f.exists()) {
                            f.inputStream().use { load(it) }
                        }
                    }
                }

                fun resolveString(
                    propKeys: List<String>,
                    envKeys: List<String>,
                    fallbackPredicate: ((String, String) -> Boolean)? = null
                ): String? {
                    for (key in propKeys) {
                        releaseProps.getProperty(key)?.takeIf { it.isNotBlank() }?.let { return it }
                        (project.findProperty(key) as? String)?.takeIf { it.isNotBlank() }?.let { return it }
                        System.getProperty(key)?.takeIf { it.isNotBlank() }?.let { return it }
                    }
                    for (key in envKeys) {
                        System.getenv(key)?.takeIf { it.isNotBlank() }?.let { return it }
                    }
                    if (fallbackPredicate != null) {
                        project.properties.entries.firstOrNull { (k, v) ->
                            v is String && v.isNotBlank() && fallbackPredicate(k, v)
                        }?.let { return it.value as String }
                        System.getenv().entries.firstOrNull { (k, v) ->
                            v.isNotBlank() && fallbackPredicate(k, v)
                        }?.let { return it.value }
                    }
                    return null
                }

                fun findExistingFile(path: String?): java.io.File? {
                    if (path.isNullOrBlank()) return null
                    return listOf(file(path), rootProject.file(path))
                        .firstOrNull { it.exists() && it.isFile }
                }

                val resolvedStorePath = resolveString(
                    propKeys = listOf(
                        "storeFile", "keystoreFile", "keystorePath",
                        "releaseStoreFile", "releaseKeystoreFile", "releaseKeystorePath",
                        "KEYSTORE_PATH", "KEYSTORE_FILE", "STORE_FILE",
                        "RELEASE_KEYSTORE_PATH", "RELEASE_KEYSTORE_FILE", "RELEASE_STORE_FILE",
                        "UPLOAD_KEYSTORE_PATH", "SIGNING_STORE_FILE"
                    ),
                    envKeys = listOf(
                        "KEYSTORE_PATH", "KEYSTORE_FILE", "STORE_FILE",
                        "RELEASE_KEYSTORE_PATH", "RELEASE_KEYSTORE_FILE", "RELEASE_STORE_FILE",
                        "ANDROID_KEYSTORE_PATH", "ANDROID_KEYSTORE_FILE",
                        "UPLOAD_KEYSTORE_PATH", "UPLOAD_KEYSTORE_FILE",
                        "SIGNING_KEYSTORE_PATH", "SIGNING_STORE_FILE",
                        "PLAY_KEYSTORE_PATH"
                    ),
                    fallbackPredicate = { key, value ->
                        val u = key.uppercase()
                        !u.contains("DEBUG") &&
                            (u.contains("KEYSTORE") || u.contains("STORE_FILE")) &&
                            !u.contains("PASS") && !u.contains("ALIAS") && !u.contains("BASE64") &&
                            findExistingFile(value) != null
                    }
                ) ?: listOf(
                    "${rootDir}/release.keystore",
                    "${projectDir}/release.keystore",
                    "${rootDir}/upload.keystore",
                    "${rootDir}/release.jks"
                ).firstOrNull { file(it).exists() }

                val candidateFile = findExistingFile(resolvedStorePath)
                if (candidateFile != null) {
                    storeFile = candidateFile
                    storePassword = resolveString(
                        propKeys = listOf(
                            "storePassword", "keystorePassword",
                            "releaseStorePassword", "releaseKeystorePassword",
                            "KEYSTORE_PASSWORD", "STORE_PASSWORD",
                            "RELEASE_KEYSTORE_PASSWORD", "RELEASE_STORE_PASSWORD",
                            "UPLOAD_KEYSTORE_PASSWORD", "SIGNING_STORE_PASSWORD"
                        ),
                        envKeys = listOf(
                            "KEYSTORE_PASSWORD", "STORE_PASSWORD",
                            "RELEASE_KEYSTORE_PASSWORD", "RELEASE_STORE_PASSWORD",
                            "ANDROID_KEYSTORE_PASSWORD", "UPLOAD_KEYSTORE_PASSWORD",
                            "SIGNING_KEYSTORE_PASSWORD", "SIGNING_STORE_PASSWORD",
                            "PLAY_KEYSTORE_PASSWORD"
                        ),
                        fallbackPredicate = { key, _ ->
                            val u = key.uppercase()
                            !u.contains("DEBUG") && (u.contains("KEYSTORE_PASS") || u.contains("STORE_PASS"))
                        }
                    )
                    keyAlias = resolveString(
                        propKeys = listOf(
                            "keyAlias", "releaseKeyAlias",
                            "KEY_ALIAS", "RELEASE_KEY_ALIAS",
                            "UPLOAD_KEY_ALIAS", "SIGNING_KEY_ALIAS"
                        ),
                        envKeys = listOf(
                            "KEY_ALIAS", "RELEASE_KEY_ALIAS",
                            "ANDROID_KEY_ALIAS", "UPLOAD_KEY_ALIAS",
                            "SIGNING_KEY_ALIAS", "PLAY_KEY_ALIAS"
                        ),
                        fallbackPredicate = { key, _ ->
                            val u = key.uppercase()
                            !u.contains("DEBUG") && u.contains("KEY_ALIAS")
                        }
                    )
                    keyPassword = resolveString(
                        propKeys = listOf(
                            "keyPassword", "releaseKeyPassword",
                            "KEY_PASSWORD", "RELEASE_KEY_PASSWORD",
                            "UPLOAD_KEY_PASSWORD", "SIGNING_KEY_PASSWORD"
                        ),
                        envKeys = listOf(
                            "KEY_PASSWORD", "RELEASE_KEY_PASSWORD",
                            "ANDROID_KEY_PASSWORD", "UPLOAD_KEY_PASSWORD",
                            "SIGNING_KEY_PASSWORD", "PLAY_KEY_PASSWORD"
                        ),
                        fallbackPredicate = { key, _ ->
                            val u = key.uppercase()
                            !u.contains("DEBUG") && u.contains("KEY_PASS") && !u.contains("KEYSTORE_PASS")
                        }
                    ) ?: storePassword
                }
            }
        }
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.work.runtime.ktx)
}
