package town.xmas

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import kotlin.test.Test

class ArchitectureTest {
    @Test
    fun waterDomainDependsOnNoOtherLayer() {
        noClasses()
            .that().resideInAPackage("town.xmas.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.application..",
                "town.xmas.api..",
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..",
            )
            .check(architecture())
    }

    @Test
    fun waterApplicationDoesNotDependOnAdapters() {
        noClasses()
            .that().resideInAPackage("town.xmas.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.api..",
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..",
            )
            .check(architecture())
    }

    @Test
    fun primaryAdaptersDoNotDependOnSecondaryAdapters() {
        noClasses()
            .that().resideInAPackage("town.xmas.api..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..",
            )
            .check(architecture())
    }

    @Test
    fun secondaryAdaptersDoNotDependOnPrimaryAdapters() {
        noClasses()
            .that().resideInAnyPackage(
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..",
            )
            .should().dependOnClassesThat().resideInAPackage("town.xmas.api..")
            .check(architecture())
    }

    @Test
    fun dashboardDomainDoesNotDependOnWaterDistribution() {
        noClasses()
            .that().resideInAPackage("town.xmas.dashboard.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.domain..",
                "town.xmas.application..",
                "town.xmas.api..",
                "town.xmas.infrastructure..",
            )
            .check(architecture())
    }

    @Test
    fun waterDistributionDoesNotDependOnDashboard() {
        noClasses()
            .that().resideInAnyPackage(
                "town.xmas.domain..",
                "town.xmas.application..",
                "town.xmas.api..",
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary.water..",
            )
            .should().dependOnClassesThat().resideInAPackage("town.xmas.dashboard..")
            .check(architecture())
    }

    private fun architecture() = ClassFileImporter().importPackages("town.xmas")
}
