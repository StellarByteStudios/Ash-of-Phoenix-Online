package de.stellarbytestudios.aoponline.integration;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Basisklasse für Tests, die bewusst gegen eine ECHTE PostgreSQL-Datenbank laufen (statt gegen
 * das schnellere, aber nicht 100%ig SQL-dialekt-identische H2) - z.B. um Flyway-Migrationen und
 * native SQL-Besonderheiten (z.B. JSON-Spalten, CASCADE-Verhalten) realistisch zu prüfen.
 *
 * <p>Markiert mit {@code @Tag("integration")}, damit diese (langsameren, einen Docker-Daemon
 * benötigenden) Tests z.B. in einer schnellen lokalen Entwicklungsschleife gezielt per
 * {@code ./gradlew test -PexcludeTags=integration} übersprungen werden können
 * (siehe docs/ARCHITECTURE.md, Abschnitt "Testarchitektur").</p>
 */
@Testcontainers
@Tag("integration")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class PostgresIntegrationTestBase {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("aop_online_it")
            .withUsername("aop_online_it")
            .withPassword("aop_online_it");

    @DynamicPropertySource
    static void overrideDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        // application-test.yml gibt standardmäßig den H2-Treiber vor (siehe dort) - für diese
        // Testcontainers-basierten Tests wird er hier gezielt auf den echten Postgres-Treiber
        // umgestellt, damit Flyway/Hibernate gegen den korrekten SQL-Dialekt arbeiten.
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }
}
