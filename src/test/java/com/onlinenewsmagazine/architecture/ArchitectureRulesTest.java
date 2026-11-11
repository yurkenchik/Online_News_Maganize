package com.onlinenewsmagazine.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Java/Spring vector of the Pipeline Rules enforcement layer (adopted into this repo).
 *
 * <p>Encodes the mechanical DDD rules as ArchUnit assertions. Runs as a normal JUnit 5 test, so a
 * failing rule fails the build (CI is the authority).
 *
 * <p>Enforces:
 *
 * <ul>
 *   <li>ARC-002 dependencies point inward only -> layeredArchitecture()
 *   <li>ARC-003 domain knows no infrastructure -> layer access rules
 *   <li>ARC-004 application knows no infrastructure impl -> layer access rules
 *   <li>ARC-005 presentation knows no infrastructure impl -> layer access rules
 *   <li>ARC-010 framework types stay at the edge -> no javax/jakarta/spring in domain
 *   <li>ARC-160 package-by-layer-within-context -> package structure assertion
 *   <li>ARC-161 framework annotations out of the domain -> no Spring stereotypes in domain
 *   <li>ARC-162 constructor injection only (no {@code @Autowired} field injection)
 *   <li>ARC-163 JPA/persistence types stay out of the domain
 * </ul>
 *
 * Canonical tree (per bounded context under {@code com.onlinenewsmagazine}):
 *
 * <pre>
 *   com.onlinenewsmagazine.&lt;context&gt;.domain
 *   com.onlinenewsmagazine.&lt;context&gt;.application
 *   com.onlinenewsmagazine.&lt;context&gt;.infrastructure
 *   com.onlinenewsmagazine.&lt;context&gt;.presentation
 * </pre>
 */
class ArchitectureRulesTest {

    private static final String BASE_PACKAGE = "com.onlinenewsmagazine";

    private static JavaClasses classesUnderTest;

    @BeforeAll
    static void importClasses() {
        classesUnderTest = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE_PACKAGE);
    }

    // ARC-002 / ARC-003 / ARC-004 / ARC-005 — the inward-only layered dependency rule.
    @Test
    void layers_only_depend_inward() {
        ArchRule rule = layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                // Bootstrap: layers are still empty, and layeredArchitecture() checks for that on its own
                // (archunit.properties does not cover it). Remove once the first bounded context lands.
                .withOptionalLayers(true)
                .layer("Domain")
                .definedBy("..domain..")
                .layer("Application")
                .definedBy("..application..")
                .layer("Infrastructure")
                .definedBy("..infrastructure..")
                .layer("Presentation")
                .definedBy("..presentation..")
                // ARC-003: nothing the domain does may reach outward.
                .whereLayer("Domain")
                .mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Presentation")
                // ARC-004: application is reachable from the edges, depends only on domain.
                .whereLayer("Application")
                .mayOnlyBeAccessedByLayers("Infrastructure", "Presentation")
                // ARC-005 + ARC-002: infrastructure & presentation are outermost; nobody inward depends on them.
                .whereLayer("Infrastructure")
                .mayNotBeAccessedByAnyLayer()
                .whereLayer("Presentation")
                .mayNotBeAccessedByAnyLayer();
        rule.check(classesUnderTest);
    }

    // ARC-003 (explicit) — domain must not import application/infrastructure/presentation.
    @Test
    void domain_imports_nothing_outward() {
        noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("..application..", "..infrastructure..", "..presentation..")
                .because("ARC-003: the domain is the innermost layer.")
                .check(classesUnderTest);
    }

    // ARC-010 + ARC-161 + ARC-163 — no framework/persistence/web types or Spring stereotypes in the domain.
    @Test
    void domain_is_free_of_framework_types() {
        noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..", // ARC-161 stereotypes + ARC-010 Spring types
                        "jakarta.persistence..", // ARC-010 / ARC-163 — JPA belongs to infrastructure
                        "javax.persistence..",
                        "jakarta.servlet..", // ARC-010 — web is presentation/infrastructure
                        "com.fasterxml.jackson..") // ARC-010 — serialization is an edge concern
                .because("ARC-010/ARC-161/ARC-163: the domain speaks no framework.")
                .check(classesUnderTest);
    }

    // ARC-161 — Spring stereotypes must not annotate domain classes.
    @Test
    void domain_classes_carry_no_spring_stereotypes() {
        noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .beAnnotatedWith("org.springframework.stereotype.Component")
                .orShould()
                .beAnnotatedWith("org.springframework.stereotype.Service")
                .orShould()
                .beAnnotatedWith("org.springframework.stereotype.Repository")
                .orShould()
                .beAnnotatedWith("org.springframework.web.bind.annotation.RestController")
                .because("ARC-161: framework annotations stay out of the domain.")
                .check(classesUnderTest);
    }

    // ARC-162 — constructor injection only: no @Autowired on fields anywhere.
    @Test
    void no_field_injection() {
        fields().should()
                .notBeAnnotatedWith("org.springframework.beans.factory.annotation.Autowired")
                .because("ARC-162: no @Autowired field injection — inject via the constructor.")
                .check(classesUnderTest);
    }

    // ARC-160 — package-by-layer-within-context: every non-shared class sits under one of the four
    // layer segments of its context. The @SpringBootApplication entrypoint conventionally lives in
    // the base (root) package, so that exact package is carved out alongside shared/architecture.
    @Test
    void every_class_lives_in_a_known_layer() {
        classes()
                .that()
                .resideOutsideOfPackages(
                        BASE_PACKAGE, // the Spring Boot entrypoint sits in the root package
                        // shared-kernel code is cross-cutting, not layered. It lives under a `shared` segment
                        // at any depth (e.g. shared.error, <context>.shared),
                        // so the carve-out matches `..shared..`, not only a `shared` directly under the root.
                        BASE_PACKAGE + "..shared..",
                        BASE_PACKAGE + ".architecture..")
                .should()
                .resideInAnyPackage("..domain..", "..application..", "..infrastructure..", "..presentation..")
                .because("ARC-160: package-by-layer-within-context — no orphan packages.")
                .check(classesUnderTest);
    }
}
