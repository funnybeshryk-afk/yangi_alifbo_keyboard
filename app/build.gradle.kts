import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Подпись берётся из keystore.properties (в .gitignore). Нет файла: release собирается неподписанным.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

// Ссылка обратной связи из gradle.properties; пусто = экран «Обратная связь» скрыт. Экранируем для XML.
val feedbackUrl = ((project.findProperty("FEEDBACK_URL") as String?) ?: "").trim()
    .replace("&", "&amp;").replace("'", "\\'").replace("\"", "\\\"")

android {
    namespace = "uz.keyboard"
    compileSdk = 36

    defaultConfig {
        // Финальный, после публикации в Google Play не меняется. namespace (uz.keyboard) от него не зависит.
        applicationId = "uz.yangialifbo.keyboardapp"
        minSdk = 24
        targetSdk = 36
        versionCode = (project.property("APP_VERSION_CODE") as String).toInt()
        versionName = project.property("APP_VERSION_NAME") as String
        resValue("string", "feedback_url", feedbackUrl)
    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (keystoreProps.isNotEmpty()) signingConfig = signingConfigs.getByName("release")
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Только для JVM-тестов, в APK/AAB не попадает. Runtime-зависимостей у приложения нет специально.
    testImplementation("junit:junit:4.13.2")
}
