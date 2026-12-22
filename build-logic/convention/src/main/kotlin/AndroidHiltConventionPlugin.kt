import internal.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")

        dependencies {
            add("implementation", libs.findLibrary("hilt-android").get())
            add("ksp", libs.findLibrary("hilt-compiler").get())
            add("kspTest", libs.findLibrary("hilt-compiler").get())
            add("testImplementation", libs.findLibrary("hilt-android-testing").get())
        }

        // Hilt reads @Metadata through kotlin-metadata-jvm, which rejects classes from a
        // Kotlin release newer than itself, and Hilt's transitive copy trails the compiler.
        // Hold it at the Kotlin version so a Kotlin bump does not wait for a Hilt release.
        // Processor classpaths only: nothing in the app uses this library.
        val kotlinMetadata = libs.findLibrary("kotlin-metadata-jvm").get()
        configurations.configureEach {
            if (name.startsWith("hiltAnnotationProcessor") || name.startsWith("ksp")) {
                resolutionStrategy.force(kotlinMetadata)
            }
        }
    }
}
