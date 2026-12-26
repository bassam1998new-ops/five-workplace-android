plugins {
    id("com.android.library")
    id("workplace.kotlin")
}

android {
    configureAndroid(this)
    resourcePrefix = path.split(":").last() + "_"
}

// A phone-test app of a module without phone tests tests nothing, but still downloads everything it would need.
val hasPhoneTests = layout.projectDirectory.dir("src/androidTest").asFile.exists()

androidComponents {
    beforeVariants { it.androidTest.enable = hasPhoneTests }
}
