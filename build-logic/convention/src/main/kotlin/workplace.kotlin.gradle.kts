import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("workplace.ktlint")
}

pluginManager.withPlugin("com.android.base") {
    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions {
            allWarningsAsErrors = true
            optIn.addAll(
                "androidx.compose.material3.ExperimentalMaterial3Api",
                "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
            )
        }
    }
}
