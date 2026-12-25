plugins {
    id("workplace.app")
}

android {
    namespace = "space.thefive.workplace"

    defaultConfig {
        applicationId = "space.thefive.workplace"
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    androidResources {
        generateLocaleConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        // The release app under the debug key, so that its cold start can be measured on a phone.
        create("measure") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(project(":core:design"))
    implementation(project(":core:shell"))
    implementation(project(":feature:agents"))
    implementation(project(":feature:chat"))
    implementation(project(":feature:now"))
    implementation(project(":feature:office"))
    implementation(project(":feature:work"))
    implementation(libs.activity.compose)
    implementation(libs.core.splashscreen)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(project(":core:testing"))

    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.truth)
}
