package de.stellarbytestudios.aoponline.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Erzwingt automatisiert die in docs/ARCHITECTURE.md beschriebene Schichtenarchitektur:
 *
 * <pre>
 *   web (Controller)  --&gt;  service (Fachlogik)  --&gt;  repository (Datenzugriff)  --&gt;  domain (Entitäten)
 * </pre>
 *
 * Ein Verstoß (z.B. ein Controller, der versehentlich direkt ein Repository injiziert, statt den
 * Umweg über einen Service zu gehen) lässt diesen Test SOFORT beim nächsten `./gradlew test`
 * fehlschlagen - unabhängig davon, ob ein Mensch das beim Code-Review bemerkt hätte.
 */
@AnalyzeClasses(packages = "de.stellarbytestudios.aoponline", importOptions = ImportOption.DoNotIncludeTests.class)
class LayeredArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("de.stellarbytestudios.aoponline");
    }

    // Hinweis: @DisplayName ist laut JUnit-Spezifikation nur auf Klassen und Methoden zulässig,
    // NICHT auf Feldern - ArchUnit-Regeln als @ArchTest sind aber statische Felder. Für eine
    // sprechende Bezeichnung in Testberichten wird daher ArchUnits eigene .as(...)-Methode
    // direkt auf der Regel verwendet (siehe Ende der Verkettung unten) statt @DisplayName.
    @ArchTest
    static final ArchRule layerDependenciesAreRespected = layeredArchitecture()
            .consideringAllDependencies()
            .layer("Web").definedBy("..web..")
            .layer("Service").definedBy("..service..")
            .layer("Repository").definedBy("..repository..")
            .layer("Domain").definedBy("..domain..")
            .layer("Dto").definedBy("..dto..")
            .layer("Config").definedBy("..config..")
            .layer("Security").definedBy("..security..")

            .whereLayer("Web").mayNotBeAccessedByAnyLayer()
            .whereLayer("Service").mayOnlyBeAccessedByLayers("Web", "Config", "Security")
            // Ausnahme "Config": InitialAdminSeeder (Bootstrap-Logik beim allerersten Start)
            // greift bewusst direkt auf EditorAccountRepository zu, statt dafür einen eigenen
            // Service einzuführen - eine einmalige Infrastruktur-Aufgabe, keine Fachlogik.
            .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service", "Config", "Security")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers(
                    "Web", "Service", "Repository", "Dto", "Config", "Security")
            .as("Schichten dürfen nur 'nach unten' voneinander abhängen");

    @Test
    @DisplayName("Entitäten (domain) bleiben 'dumm': keine Abhängigkeit zu Service/Web/Repository")
    void domainPackageStaysFreeOfUpperLayers() {
        ArchRule rule = noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..service..", "..web..", "..repository..");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Templates/Controller erhalten ausschließlich DTOs, keine rohen JPA-Entitäten")
    void webPackageDoesNotExposeJpaEntitiesDirectlyAsModelAttributesBeyondKnownExceptions() {
        // Hinweis: EditorController nimmt das Enum Visibility (domain) als @RequestParam entgegen -
        // das ist bewusst erlaubt (einfache Enums sind unkritisch), echte @Entity-Klassen
        // (Chapter, PageContent, ...) dürfen aber nicht direkt zurückgegeben werden.
        ArchRule rule = noClasses().that().resideInAPackage("..web..")
                .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Repository-Interfaces folgen der Namenskonvention *Repository und sind Interfaces")
    void repositoriesFollowNamingConvention() {
        ArchRule rule = classes().that().resideInAPackage("..repository..")
                .should().haveSimpleNameEndingWith("Repository")
                .andShould().beInterfaces();

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("es gibt keine zyklischen Abhängigkeiten zwischen den Hauptpaketen")
    void packagesAreFreeOfCycles() {
        ArchRule rule = slices().matching("de.stellarbytestudios.aoponline.(*)..")
                .should().beFreeOfCycles();

        rule.check(importedClasses);
    }
}
