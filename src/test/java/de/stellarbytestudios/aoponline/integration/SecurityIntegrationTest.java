package de.stellarbytestudios.aoponline.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Schneller Integrationstest (volle Spring-Boot-Anwendung gegen H2, KEIN Testcontainers nötig),
 * der sicherstellt, dass die in SecurityConfig definierten Zugriffsregeln tatsächlich wirksam sind -
 * unabhängig von der konkreten Fachlogik der Controller.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Spring-Security-Konfiguration: Zugriffsschutz auf /editor/**")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("ein nicht eingeloggter Besucher wird von /editor/** zum Login umgeleitet")
    void unauthenticatedAccessToEditorIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/editor/neu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("ein öffentlicher Lesepfad bleibt ohne Login erreichbar")
    void publicReadPathStaysAccessibleWithoutLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "test-editor", roles = {"EDITOR"})
    @DisplayName("eine eingeloggte Person mit Rolle EDITOR darf /editor/neu aufrufen")
    void authenticatedEditorCanAccessEditorPaths() throws Exception {
        mockMvc.perform(get("/editor/neu"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "plain-user", roles = {"SOMETHING_ELSE"})
    @DisplayName("eine eingeloggte Person OHNE Rolle EDITOR/ADMIN wird mit 403 abgewiesen")
    void authenticatedNonEditorIsForbidden() throws Exception {
        mockMvc.perform(get("/editor/neu"))
                .andExpect(status().isForbidden());
    }
}
