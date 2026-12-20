package com.nfclick.shared.arch;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class ArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void load() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.nfclick");
    }

    @Test
    void layersFollowDependencyRule() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .layer("Presentation").definedBy("com.nfclick.*.presentation..")
                .layer("Application").definedBy("com.nfclick.*.application..")
                .layer("Domain").definedBy("com.nfclick.*.domain..")
                .layer("Infrastructure").definedBy("com.nfclick.*.infrastructure..")
                .whereLayer("Presentation").mayNotBeAccessedByAnyLayer()
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Presentation", "Infrastructure")
                .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
                .check(classes);
    }

    @Test
    void domainDoesNotDependOnFrameworks() {
        noClasses().that().resideInAPackage("com.nfclick.*.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "jakarta.persistence..", "jakarta.servlet..",
                        "com.nfclick.*.infrastructure..", "com.nfclick.*.presentation..")
                .check(classes);
    }

    @Test
    void applicationDoesNotDependOnInfrastructure() {
        noClasses().that().resideInAPackage("com.nfclick.*.application..")
                .should().dependOnClassesThat().resideInAPackage("com.nfclick.*.infrastructure..")
                .check(classes);
    }

    @Test
    void featurePresentationDoesNotDependOnRepositoriesOrInfrastructure() {
        noClasses().that().resideInAnyPackage(
                        "com.nfclick.regtag.presentation..",
                        "com.nfclick.operation.presentation..",
                        "com.nfclick.tagscan.presentation..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.nfclick.*.domain.repository..",
                        "com.nfclick.*.infrastructure..")
                .check(classes);
    }

    @Test
    void noCyclesBetweenModules() {
        slices().matching("com.nfclick.(*)..").should().beFreeOfCycles().check(classes);
    }
}
