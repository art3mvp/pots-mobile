package dev.pots.mobile.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test

/**
 * The dependency rules between the layers, checked against the source code of every module.
 *
 * The user interface and the data layer both depend on the domain, and never on each other; the
 * domain depends on neither and on no framework.
 */
class LayerDependencyTest {
    private val domain = production("shared/domain")
    private val data = production("shared/data")
    private val designSystem = production("designsystem")
    private val app = production("composeApp")

    @Test
    fun theDomainUsesNoFramework() {
        domain.files.assertFalse { file ->
            file.imports.any { import -> FrameworkPackages.any { import.name.startsWith(it) } }
        }
    }

    @Test
    fun theDomainKnowsNoOtherLayer() {
        domain.files.assertFalse { file ->
            file.imports.any { it.name.startsWith("dev.pots.mobile.") && !it.name.startsWith(DOMAIN) }
        }
    }

    @Test
    fun theDataLayerKnowsNoUserInterface() {
        data.files.assertFalse { file ->
            file.imports.any { it.name.startsWith(COMPOSE) || it.name.startsWith(DESIGN_SYSTEM) }
        }
    }

    @Test
    fun theDesignSystemKnowsNoBusiness() {
        designSystem.files.assertFalse { file ->
            file.imports.any { it.name.startsWith(DOMAIN) || it.name.startsWith(DATA) || it.name.startsWith(KTOR) }
        }
    }

    @Test
    fun screensReachTheBackendOnlyThroughTheDomain() {
        app.files
            .filterNot { it.packagee?.name?.startsWith(WIRING) == true }
            .assertFalse { file -> file.imports.any { it.name.startsWith(DATA) || it.name.startsWith(KTOR) } }
    }

    @Test
    fun repositoryImplementationsImplementADomainInterface() {
        data
            .classes()
            .filter { it.resideInPackage("$DATA.repository..") }
            .assertTrue { type ->
                val domainInterfaces =
                    type.containingFile.imports
                        .filter { it.name.startsWith("$DOMAIN.repository.") }
                        .map { it.name.substringAfterLast('.') }
                type.parents().any { it.name in domainInterfaces }
            }
    }

    private fun production(module: String): KoScope =
        Konsist.scopeFromDirectory(module).slice {
            "/src/" in it.path &&
                "Test/" !in it.path
        }

    private companion object {
        const val DOMAIN = "dev.pots.mobile.domain"
        const val DATA = "dev.pots.mobile.data"
        const val DESIGN_SYSTEM = "dev.pots.mobile.designsystem"

        /** The one package of the app that may see the data layer: it wires implementations to interfaces. */
        const val WIRING = "dev.pots.mobile.di"
        const val COMPOSE = "androidx.compose"
        const val KTOR = "io.ktor"
        val FrameworkPackages = listOf(COMPOSE, KTOR, "androidx.", "android.", "org.koin", "kotlinx.serialization")
    }
}
