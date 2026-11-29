package l10n

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when the iPhone app lacks a purpose string that the App Store upload asks for,
 * or when a purpose string has no entry in `InfoPlist.xcstrings` and so shows in English in every language.
 */
@CacheableTask
abstract class VerifyPurposeStrings : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val infoPlist: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val entitlements: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val infoPlistCatalog: RegularFileProperty

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun verify() {
        val keys = PLIST_KEY.findAll(infoPlist.get().asFile.readText()).map { it.groupValues[1] }.toSet()
        val entitled = PLIST_KEY.findAll(entitlements.get().asFile.readText()).map { it.groupValues[1] }.toSet()
        val translated = Catalog(infoPlistCatalog.get().asFile).strings.keys
        val problems = buildList {
            for ((entitlement, required) in REQUIRED_PURPOSE_STRINGS) {
                if (entitlement in entitled) (required - keys).forEach { add("Info.plist: $entitlement needs $it.") }
            }
            (keys.filter { it.endsWith("UsageDescription") } - translated).forEach { add("InfoPlist.xcstrings: $it has no entry.") }
        }
        report.get().asFile.writeText(problems.joinToString("\n"))
        if (problems.isNotEmpty()) throw GradleException("Purpose strings have ${problems.size} problems:\n" + problems.joinToString("\n") { "- $it" })
    }

    private companion object {
        val PLIST_KEY = Regex("<key>([^<]+)</key>")

        // App Store Connect rejects the upload without the update string, also when the app only reads from Health.
        val REQUIRED_PURPOSE_STRINGS = mapOf(
            "com.apple.developer.healthkit" to setOf("NSHealthShareUsageDescription", "NSHealthUpdateUsageDescription"),
        )
    }
}
