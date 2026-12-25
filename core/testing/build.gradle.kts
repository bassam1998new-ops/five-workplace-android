plugins {
    id("workplace.library")
}

android {
    namespace = "space.thefive.workplace.core.testing"
}

dependencies {
    api(libs.compose.ui.test.junit4)

    implementation(project(":core:design"))
    implementation(libs.junit)
    implementation(libs.robolectric)
    implementation(libs.roborazzi)
    implementation(libs.roborazzi.compose)
    implementation(libs.truth)
}
