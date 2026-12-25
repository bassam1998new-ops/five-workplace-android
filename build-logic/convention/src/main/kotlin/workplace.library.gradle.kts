plugins {
    id("com.android.library")
    id("workplace.kotlin")
}

android {
    configureAndroid(this)
    resourcePrefix = path.split(":").last() + "_"
}
