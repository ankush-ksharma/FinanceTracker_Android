plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}

// Keep build artifacts out of OneDrive to avoid AccessDeniedException during mergeDebugResources.
subprojects {
    System.getenv("LOCALAPPDATA")?.let { localAppData ->
        layout.buildDirectory.set(file("$localAppData/FinanceTracker-build/$name"))
    }
}
