plugins {
    id("workplace.library")
    id("workplace.pictures")
}

android {
    namespace = "space.thefive.workplace.core.shell"
}

dependencies {
    api(libs.navigation3.runtime)

    implementation(project(":core:design"))
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.navigation3)
    implementation(libs.navigation3.ui)

    testImplementation(project(":core:testing"))
}
