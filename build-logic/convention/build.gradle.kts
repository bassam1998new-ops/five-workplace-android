plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.agp)
    implementation(libs.kotlin.gradle)
    implementation(libs.kotlin.compose.gradle)
    implementation(libs.kotlin.serialization.gradle)
    implementation(libs.ksp.gradle)
    implementation(libs.hilt.gradle)
    implementation(libs.ktlint.gradle)
    implementation(libs.roborazzi.gradle)
}
