group = "app.timbuckrue.nyt-morphe-patches"

patches {
    about {
        name = "NYT Games Morphe Patches"
        description = "Morphe patches for the NYT Games app (Wordle, Crossword, Spelling Bee, ...)."
        source = "https://github.com/TimBuckrue/nyt-morphe-patches"
        author = "TimBuckrue"
        contact = "https://github.com/TimBuckrue"
        website = "https://github.com/TimBuckrue/nyt-morphe-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath: Configuration by configurations.creating

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
