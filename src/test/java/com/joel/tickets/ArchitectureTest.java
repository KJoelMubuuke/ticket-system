package com.joel.tickets;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Dependencies point inwards: console and infrastructure -> application -> domain. */
@AnalyzeClasses(packages = "com.joel.tickets", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainIsIndependent = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..", "..infrastructure..", "..console..", "org.hibernate..");

    @ArchTest
    static final ArchRule applicationDependsOnlyOnTheDomain = noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..console..", "org.hibernate..");

    @ArchTest
    static final ArchRule consoleDoesNotTouchTheDatabase = noClasses().that().resideInAPackage("..console..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "org.hibernate..");
}
