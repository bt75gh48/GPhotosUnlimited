plugins {
    id("com.android.application")
}

android {
    namespace = "com.rev4n.unlimitedphotos"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.rev4n.unlimitedphotos"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

tasks.register<Copy>("copyDex") {
    from(layout.buildDirectory.file("intermediates/dex/release/minifyReleaseWithR8/classes.dex"))
    into(rootProject.layout.projectDirectory.dir("out"))
}

afterEvaluate {
    tasks.named("assembleRelease").configure {
        finalizedBy("copyDex")
    }
}
