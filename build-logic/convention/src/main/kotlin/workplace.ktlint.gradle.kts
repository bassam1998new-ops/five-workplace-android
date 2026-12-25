plugins {
    id("org.jlleitschuh.gradle.ktlint")
}

ktlint {
    version = catalog.version("ktlint")
    filter {
        exclude { it.file.path.contains("/build/") }
    }
}

dependencies {
    ktlintRuleset(catalog.library("compose-rules-ktlint"))
}
