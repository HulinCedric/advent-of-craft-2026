package town.xmas;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "town.xmas")
public class ArchitectureTest {
    @ArchTest
    static final ArchRule waterDomainDependsOnNoOtherLayer =
        noClasses().that().resideInAPackage("town.xmas.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.application..", "town.xmas.api..",
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..");

    @ArchTest
    static final ArchRule waterApplicationDoesNotDependOnAdapters =
        noClasses().that().resideInAPackage("town.xmas.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.api..", "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..");

    @ArchTest
    static final ArchRule primaryAdaptersDoNotDependOnSecondaryAdapters =
        noClasses().that().resideInAPackage("town.xmas.api..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..");

    @ArchTest
    static final ArchRule secondaryAdaptersDoNotDependOnPrimaryAdapters =
        noClasses().that().resideInAnyPackage(
                "town.xmas.infrastructure.persistence..",
                "town.xmas.infrastructure.secondary..")
            .should().dependOnClassesThat().resideInAPackage("town.xmas.api..");

    @ArchTest
    static final ArchRule dashboardDomainDoesNotDependOnWaterDistribution =
        noClasses().that().resideInAPackage("town.xmas.dashboard.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "town.xmas.domain..", "town.xmas.application..",
                "town.xmas.api..", "town.xmas.infrastructure..");

    @ArchTest
    static final ArchRule waterDistributionDoesNotDependOnDashboard =
        noClasses().that().resideInAnyPackage(
                "town.xmas.domain..", "town.xmas.application..",
                "town.xmas.api..", "town.xmas.infrastructure.persistence..")
            .should().dependOnClassesThat().resideInAPackage("town.xmas.dashboard..");
}
