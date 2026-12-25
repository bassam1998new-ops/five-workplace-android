plugins {
    id("workplace.library")
    id("workplace.pictures")
}

dependencies {
    implementation(project(":core:design"))
    implementation(project(":core:shell"))
    debugImplementation(catalog.library("compose-ui-tooling-preview"))
    testImplementation(project(":core:testing"))
}
