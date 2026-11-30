// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // KSP and Hilt must be declared in the same scope (both at the root,
    // both applied in :app), otherwise the Hilt plugin loads KSP in a
    // different class loader and fails during configuration.
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}