plugins {
    alias(libs.plugins.android.application) apply false
    // Not applied: only raises AGP's built-in Kotlin to this version.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.compose.compiler) apply false
}
