plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.devtools.ksp") version "2.3.1" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.10" apply false
}