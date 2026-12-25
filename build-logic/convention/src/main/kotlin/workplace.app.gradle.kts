plugins {
    id("com.android.application")
    id("workplace.kotlin")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    configureAndroid(this)
    defaultConfig.targetSdk = catalog.version("targetSdk").toInt()
}

dependencies {
    implementation(catalog.library("hilt-android"))
    ksp(catalog.library("hilt-compiler"))
}
