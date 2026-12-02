package org.fintech.transfer.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that the web UI static resources are served by Spring Boot alongside
 * the REST endpoints. The app is configured with {@code server.servlet.context-path=/api},
 * so in a real servlet container the UI is reached at {@code /api/}. MockMvc does not
 * apply the context path (the container normally strips it before dispatching), so the
 * requests below use the servlet-relative paths ({@code /}, {@code /css/...}, {@code /js/...}).
 */
@SpringBootTest(properties = "server.servlet.context-path=/api")
@AutoConfigureMockMvc
class WebUiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("The welcome page maps the root to index.html")
    void servesWelcomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    @DisplayName("The index page is served with the expected content")
    void servesIndexPage() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Payment Transfer")))
                .andExpect(content().string(containsString("<form id=\"transfer-form\"")));
    }

    @Test
    @DisplayName("The stylesheet is served at /css/styles.css")
    void servesStylesheet() throws Exception {
        mockMvc.perform(get("/css/styles.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".app-header")));
    }

    @Test
    @DisplayName("The app JavaScript is served at /js/app.js")
    void servesAppScript() throws Exception {
        mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/transfer")))
                .andExpect(content().string(containsString("transaction.type")));
    }

    @Test
    @DisplayName("The API wrapper JavaScript is served at /js/api.js")
    void servesApiScript() throws Exception {
        mockMvc.perform(get("/js/api.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API_BASE")));
    }
}
