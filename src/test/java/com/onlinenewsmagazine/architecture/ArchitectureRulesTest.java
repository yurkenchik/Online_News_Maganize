package com.onlinenewsmagazine.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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

    private static final List<String> CONTEXTS = List.of(
            "accounts",
            "advertising",
            "editorial",
            "engagement",
            "newsfeed",
            "notifications",
            "personalisation",
            "platform",
            "subscriptions",
            "userprofile");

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

    // AR-02 — a context reaches another one only from its infrastructure, and only through what is published.
    @Test
    void contexts_meet_only_through_published_contracts() {
        for (String caller : contextsWithCode()) {
            for (String callee : contextsWithCode()) {
                if (caller.equals(callee) || callee.equals("platform")) {
                    continue;
                }
                noClasses()
                        .that()
                        .resideInAPackage(inside(caller))
                        .and()
                        .resideOutsideOfPackage(inside(caller + ".infrastructure"))
                        .should()
                        .dependOnClassesThat()
                        .resideInAPackage(inside(callee))
                        .because("AR-02: only the infrastructure of " + caller + " talks to " + callee)
                        .check(classesUnderTest);
                noClasses()
                        .that()
                        .resideInAPackage(inside(caller))
                        .should()
                        .dependOnClassesThat(resideInAPackage(inside(callee))
                                .and(resideOutsideOfPackage(inside(callee + ".application.published"))))
                        .because("AR-02: " + callee + " is used only through application.published")
                        .check(classesUnderTest);
            }
        }
    }

    // AR-02 — platform serves the modules: its ports are implemented in their infrastructure, and their
    // presentation uses only what platform publishes.
    @Test
    void platform_is_used_through_its_ports_and_published_contracts() {
        for (String caller : contextsWithCode()) {
            if (caller.equals("platform")) {
                continue;
            }
            noClasses()
                    .that()
                    .resideInAnyPackage(inside(caller + ".domain"), inside(caller + ".application"))
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage(inside("platform"))
                    .check(classesUnderTest);
            noClasses()
                    .that()
                    .resideInAPackage(inside(caller + ".presentation"))
                    .should()
                    .dependOnClassesThat(resideInAPackage(inside("platform"))
                            .and(resideOutsideOfPackage(inside("platform.application.published"))))
                    .check(classesUnderTest);
            noClasses()
                    .that()
                    .resideInAPackage(inside(caller + ".infrastructure"))
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            inside("platform.infrastructure"),
                            inside("platform.presentation"),
                            inside("platform.application.usecase"))
                    .check(classesUnderTest);
        }
    }

    // NEWS-FR-02 — platform knows no module, and Accounts knows no other business module.
    @Test
    void platform_and_accounts_know_no_business_module() {
        noClasses()
                .that()
                .resideInAPackage(inside("platform"))
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(CONTEXTS.stream()
                        .filter(context -> !context.equals("platform"))
                        .map(ArchitectureRulesTest::inside)
                        .toArray(String[]::new))
                .check(classesUnderTest);
        noClasses()
                .that()
                .resideInAPackage(inside("accounts"))
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(CONTEXTS.stream()
                        .filter(context -> !context.equals("platform") && !context.equals("accounts"))
                        .map(ArchitectureRulesTest::inside)
                        .toArray(String[]::new))
                .check(classesUnderTest);
    }

    // AR-03 — ports and repositories are interfaces of the domain; adapters sit in the infrastructure.
    @Test
    void ports_are_in_the_domain_and_adapters_in_the_infrastructure() {
        classes()
                .that()
                .resideInAnyPackage("..domain.port..", "..domain.repository..")
                .should()
                .beInterfaces()
                .check(classesUnderTest);
        classes()
                .that()
                .haveSimpleNameEndingWith("Adapter")
                .should()
                .resideInAPackage("..infrastructure..")
                .check(classesUnderTest);
    }

    // AR-11 — a vendor's classes are seen only in that vendor's folder; the composition root wires them.
    @Test
    void vendor_classes_stay_in_their_vendor_folder() {
        Map<String, String> folderOfVendor = Map.of(
                "com.nimbusds..", "..infrastructure.vendors.nimbus..",
                "org.bouncycastle..", "..infrastructure.vendors.bouncycastle..",
                "org.springframework.jdbc..", "..infrastructure.vendors.postgresql..");
        folderOfVendor.forEach((vendor, folder) -> noClasses()
                .that()
                .resideOutsideOfPackages(folder, BASE_PACKAGE)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(vendor)
                .because("AR-11: " + vendor + " belongs in " + folder)
                .check(classesUnderTest));
    }

    // FMT-015 / FMT-017 — a name shows its responsibility: use cases, their inputs, and what controllers receive.
    @Test
    void names_show_the_responsibility() {
        classes()
                .that()
                .resideInAPackage("..application.usecase..")
                .should()
                .haveSimpleNameEndingWith("UseCase")
                .check(classesUnderTest);
        classes()
                .that()
                .resideInAPackage("..application.command..")
                .should()
                .haveSimpleNameEndingWith("Command")
                .orShould()
                .haveSimpleNameEndingWith("Query")
                .check(classesUnderTest);
    }

    // ARC-010 — the application layer knows no framework: not for wiring, and not for transactions.
    @Test
    void application_knows_no_framework() {
        noClasses()
                .that()
                .resideInAPackage("..application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.springframework..", "jakarta..", "com.fasterxml..")
                .check(classesUnderTest);
    }

    // FMT-093 — a collaborator is named for its role (idGenerator), never by a bare noun (ids).
    @Test
    void collaborators_are_named_for_their_role() {
        fields().that()
                .areDeclaredInClassesThat()
                .resideOutsideOfPackage("..domain..")
                .and()
                .areDeclaredInClassesThat()
                .areNotRecords()
                .and()
                .areNotStatic()
                .and()
                .doNotHaveModifier(JavaModifier.SYNTHETIC)
                .should(endWithTheNameOfTheirType())
                .check(classesUnderTest);
    }

    private static ArchCondition<JavaField> endWithTheNameOfTheirType() {
        return new ArchCondition<>("end with the name of their type") {
            @Override
            public void check(JavaField field, ConditionEvents events) {
                JavaClass type = field.getRawType();
                boolean collaborator =
                        resideInAnyPackage(BASE_PACKAGE + "..", "org.springframework..", "com.fasterxml.jackson..")
                                        .test(type)
                                && !type.isEnum()
                                && !resideInAPackage("..domain.vo..").test(type);
                if (collaborator
                        && !field.getName()
                                .toLowerCase(Locale.ROOT)
                                .endsWith(type.getSimpleName().toLowerCase(Locale.ROOT))) {
                    events.add(SimpleConditionEvent.violated(
                            field, field.getFullName() + " is a " + type.getSimpleName()));
                }
            }
        };
    }

    // ARC-153 / ARC-156 — what a controller receives and answers is defined in presentation, never further inside.
    @Test
    void controllers_speak_only_in_contracts_of_the_presentation() {
        methods()
                .that()
                .areDeclaredInClassesThat()
                .areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
                .should(answerWithoutInnerTypes())
                .check(classesUnderTest);
        methods()
                .that()
                .areMetaAnnotatedWith("org.springframework.web.bind.annotation.RequestMapping")
                .should(receiveBodiesNamedRequest())
                .check(classesUnderTest);
    }

    private static ArchCondition<JavaMethod> answerWithoutInnerTypes() {
        return new ArchCondition<>("answer without types of the application or the domain") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                method.getReturnType().getAllInvolvedRawTypes().stream()
                        .filter(type -> resideInAnyPackage("..application..", "..domain..")
                                .test(type))
                        .forEach(type -> events.add(SimpleConditionEvent.violated(
                                method, method.getFullName() + " answers with " + type.getName())));
            }
        };
    }

    private static ArchCondition<JavaMethod> receiveBodiesNamedRequest() {
        return new ArchCondition<>("receive bodies whose name ends with Request") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                method.getParameters().stream()
                        .filter(body -> body.isAnnotatedWith("org.springframework.web.bind.annotation.RequestBody"))
                        .filter(body -> !body.getRawType().getSimpleName().endsWith("Request"))
                        .forEach(body -> events.add(SimpleConditionEvent.violated(
                                method,
                                method.getFullName() + " receives "
                                        + body.getRawType().getName())));
            }
        };
    }

    private static String inside(String path) {
        return BASE_PACKAGE + "." + path + "..";
    }

    /** A module joins these rules with its first class. */
    private static List<String> contextsWithCode() {
        return CONTEXTS.stream()
                .filter(context -> classesUnderTest.stream()
                        .anyMatch(type -> type.getPackageName().startsWith(BASE_PACKAGE + "." + context + ".")))
                .toList();
    }
}
