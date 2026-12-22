package io.github.avg27.recovery.incident;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GrafanaWebhookController.class)
class GrafanaWebhookControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void 경보를_받으면_202를_반환한다() throws Exception {
        mockMvc.perform(post("/webhooks/grafana")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"firing\",\"alerts\":[]}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("accepted"));
    }
}
