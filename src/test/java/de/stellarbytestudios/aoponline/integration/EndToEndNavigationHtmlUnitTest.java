package de.stellarbytestudios.aoponline.integration;

import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlAnchor;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * "Echter" Ende-zu-Ende-Test: startet die VOLLSTÄNDIGE Spring-Boot-Anwendung auf einem zufälligen
 * Port (inkl. echtem Servlet-Container, Thymeleaf-Rendering, Security-Filterkette, Flyway-Seed-Daten)
 * und simuliert mit HtmlUnit einen Browser, der tatsächlich auf der Seite klickt - im Unterschied
 * zu den schnelleren MockMvc-Tests wird hier das GESAMTE gerenderte HTML inklusive Navigation
 * durchlaufen.
 *
 * <p>HtmlUnit statt Selenium: Für einen Raspberry Pi als Ziel-Produktivumgebung und eine
 * ressourcenschonende CI ist ein "echter" Browser (Chrome/Firefox per Selenium) unverhältnismäßig
 * schwergewichtig. HtmlUnit interpretiert echtes HTML/CSS/JS in einem headless Java-Browser-Motor
 * und reicht für die hier relevanten Fragestellungen (Rendert die Seite? Funktionieren Links?) aus.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Ende-zu-Ende (HtmlUnit): von der Landing-Page zu einer Kapitelseite klicken")
class EndToEndNavigationHtmlUnitTest {

    @LocalServerPort
    private int port;

    private WebClient webClient;

    @BeforeEach
    void setUp() {
        webClient = new WebClient();
        webClient.getOptions().setCssEnabled(false);
        webClient.getOptions().setJavaScriptEnabled(false); // reines Server-HTML wird geprüft
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
    }

    @AfterEach
    void tearDown() {
        webClient.close();
    }

    @Test
    @DisplayName("Landing-Page lädt und enthält einen funktionierenden Link zu 'Grundmechaniken'")
    void landingPageLinksToGrundmechaniken() throws Exception {
        HtmlPage landingPage = webClient.getPage(baseUrl());

        assertThat(landingPage.getTitleText()).contains("Ash of Phoenix Online");

        HtmlAnchor grundmechanikenLink = landingPage.getAnchorByHref("/wiki/grundmechaniken");
        HtmlPage targetPage = grundmechanikenLink.click();

        assertThat(targetPage.getUrl().toString()).endsWith("/wiki/grundmechaniken");
        assertThat(targetPage.asNormalizedText()).contains("Grundmechaniken");
    }

    @Test
    @DisplayName("ein als DM_ONLY markiertes Kapitel ist für einen anonymen Besucher nicht per direktem Aufruf erreichbar")
    void dmOnlyChapterReturnsNotFoundForAnonymousVisitor() throws Exception {
        HtmlPage page = webClient.getPage(baseUrl() + "/wiki/npcs");

        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(404);
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }
}
