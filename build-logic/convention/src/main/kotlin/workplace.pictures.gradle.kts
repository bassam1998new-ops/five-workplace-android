plugins {
    id("com.android.library")
    id("io.github.takahirom.roborazzi")
}

roborazzi {
    outputDir = layout.projectDirectory.dir("src/test/pictures")
}

dependencies {
    testImplementation(catalog.library("roborazzi"))
    testImplementation(catalog.library("roborazzi-compose"))
}
