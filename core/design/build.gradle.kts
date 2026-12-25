plugins {
    id("workplace.library")
    id("workplace.pictures")
}

android {
    namespace = "space.thefive.workplace.core.design"
}

dependencies {
    implementation(libs.graphics.shapes)

    debugImplementation(libs.activity.compose)

    testImplementation(project(":core:testing"))
}
