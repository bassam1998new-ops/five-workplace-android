import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

internal val Project.catalog: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(alias: String): String = findVersion(alias).get().requiredVersion

internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).get()

internal fun Project.configureAndroid(android: CommonExtension) {
    android.compileSdk = catalog.version("compileSdk").toInt()
    android.buildToolsVersion = catalog.version("buildTools")
    android.defaultConfig.minSdk = catalog.version("minSdk").toInt()
    android.buildFeatures.compose = true

    android.compileOptions.sourceCompatibility = JavaVersion.toVersion(catalog.version("java"))
    android.compileOptions.targetCompatibility = JavaVersion.toVersion(catalog.version("java"))

    android.lint.warningsAsErrors = true
    android.lint.abortOnError = true
    android.lint.checkDependencies = false
    android.lint.lintConfig = rootProject.file("config/lint.xml")

    android.testOptions.unitTests.isIncludeAndroidResources = true
    android.testOptions.unitTests.all { test ->
        test.maxHeapSize = "1g"
        test.systemProperty("robolectric.graphicsMode", "NATIVE")
        test.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
        test.failOnNoDiscoveredTests.set(true)
    }

    dependencies {
        add("implementation", catalog.library("compose-foundation"))
        add("implementation", catalog.library("compose-material3"))
        add("implementation", catalog.library("compose-ui"))

        add("testImplementation", catalog.library("junit"))
        add("testImplementation", catalog.library("truth"))
        add("testImplementation", catalog.library("robolectric"))
        add("testImplementation", catalog.library("androidx-test-junit"))
        add("testImplementation", catalog.library("compose-ui-test-junit4"))
        add("debugImplementation", catalog.library("compose-ui-test-manifest"))
    }
}
