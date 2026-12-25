plugins {
    id("workplace.library")
}

android {
    namespace = "space.thefive.workplace.core.shell"
}

dependencies {
    implementation(project(":core:design"))
}
