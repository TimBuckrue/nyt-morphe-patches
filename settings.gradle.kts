rootProject.name = "nyt-morphe-patches"

pluginManagement {
    repositories {
        // Local builds of Morphe's gradle plugin (app.morphe.patches v1.3.3).
        // In CI these resolve from maven.pkg.github.com/MorpheApp/registry.
        maven {
            name = "LocalMorphePlugin"
            url = uri("/home/brayden/work-nyt/mgp-build-repo")
        }
        maven {
            name = "LocalMorphePatcher"
            url = uri("/home/brayden/work-nyt/patcher-build-repo")
        }
        gradlePluginPortal()
        google()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

// The Morphe plugin adds MorpheApp/registry to dependencyResolutionManagement
// with GITHUB_ACTOR/GITHUB_TOKEN credentials (GPR-hosted artifacts). Prepend
// local mirrors of those artifacts so the build works without a PAT; CI keeps
// using the registry via the same credentials the plugin configures.
gradle.settingsEvaluated {
    dependencyResolutionManagement {
        repositories {
            maven {
                name = "LocalMorphePatcherDeps"
                url = uri("/home/brayden/work-nyt/patcher-build-repo")
                content {
                    includeGroup("app.morphe")
                }
            }
            maven {
                name = "LocalMorphePluginDeps"
                url = uri("/home/brayden/work-nyt/mgp-build-repo")
                content {
                    includeGroup("app.morphe")
                }
            }
        }
        // Move locally-added repos to the front, ahead of the plugin's registry.
        val originals = ArrayList(repositories)
        repositories.clear()
        repositories.addAll(originals.filter { it.name.startsWith("LocalMorphe") })
        repositories.addAll(originals.filter { !it.name.startsWith("LocalMorphe") })
    }
}

plugins {
    id("app.morphe.patches") version "1.3.3"
}
