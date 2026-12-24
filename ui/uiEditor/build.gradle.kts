plugins {
    id("composeMultiplatformConvention")
    alias(libs.plugins.roborazzi)
}

kotlin {
    android.namespace = "template.ui.editor"
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.coreCommon)
            implementation(projects.core.corePref)
            implementation(projects.ui.uiCommon)
        }

        androidMain.dependencies {
            implementation(libs.androidx.remote.creation)
            implementation(libs.androidx.remote.creation.compose)
            implementation(libs.androidx.remote.core)
            implementation(libs.androidx.remote.foundation)
        }

        jvmMain.dependencies {
            implementation(libs.androidx.remote.creation)
            implementation(libs.androidx.remote.creation.compose)
            implementation(libs.androidx.remote.core)
        }

        androidHostTest.dependencies {
            implementation(libs.androidx.remote.player.compose)
            implementation(libs.androidx.remote.player.core)
            implementation(libs.robolectric)
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
        }

        jvmTest.dependencies {
            implementation(libs.roborazzi.compose.desktop)
        }

        iosTest.dependencies {
            implementation(libs.roborazzi.compose.ios)
        }
    }
}

// Directory for reference images
roborazzi.outputDir.set(file("src/screenshots"))
