// Apply after workplace.app or workplace.library, which bring the tests this adds to.
plugins {
    id("io.github.takahirom.roborazzi")
}

roborazzi {
    outputDir = layout.projectDirectory.dir("src/test/pictures")
}

dependencies {
    "testImplementation"(catalog.library("roborazzi"))
    "testImplementation"(catalog.library("roborazzi-compose"))
}
