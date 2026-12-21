package com.nfclick.shared.arch;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class ModuleBoundariesTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.nfclick");
    }

    @Test
    void modulesHaveNoCycles() {
        slices().matching("com.nfclick.(*)..")
                .should().beFreeOfCycles()
                .check(classes);
    }

    @Test
    void tagscanIsIndependent() {
        noClasses().that().resideInAPackage("com.nfclick.tagscan..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("com.nfclick.regtag..", "com.nfclick.operation..")
                .check(classes);
    }

    @Test
    void regtagDoesNotDependOnOperationOrTagscan() {
        noClasses().that().resideInAPackage("com.nfclick.regtag..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("com.nfclick.operation..", "com.nfclick.tagscan..")
                .check(classes);
    }

    @Test
    void operationDoesNotDependOnTagscan() {
        noClasses().that().resideInAPackage("com.nfclick.operation..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.nfclick.tagscan..")
                .check(classes);
    }

    @Test
    void operationDoesNotDependOnRegistryDomainOrPersistence() {
        noClasses().that().resideInAPackage("com.nfclick.operation..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "com.nfclick.regtag.domain..",
                        "com.nfclick.regtag.infrastructure..")
                .check(classes);
    }
}
