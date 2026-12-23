package io.github.avg27.recovery.incident;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "recovery.webhook.token=test-token")
@AutoConfigureMockMvc
@Testcontainers
class GrafanaWebhookControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void clean() {
        jdbc.sql("TRUNCATE outbox_event, alert_raw, incident RESTART IDENTITY").update();
    }

    @Test
    void 여러_경보는_경보별로_나눠_저장한다_FR_EVT_01() throws Exception {
        send(alert("firing", "order-api", "2026-12-23T05:00:00Z") + "," + alert("firing", "pay-api", "2026-12-23T05:00:00Z"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.incidentIds.length()").value(2));

        assertThat(count("incident")).isEqualTo(2);
        assertThat(count("alert_raw")).isEqualTo(2);
        assertThat(count("outbox_event")).isEqualTo(2);
    }

    @Test
    void 같은_경보를_동시에_100번_보내도_장애는_1건이다_FR_EVT_03() throws Exception {
        var calls = new ArrayList<Callable<Integer>>();
        for (int i = 0; i < 100; i++) {
            calls.add(() -> send(alert("firing", "order-api", "2026-12-23T05:00:00Z"))
                    .andReturn().getResponse().getStatus());
        }
        try (var pool = Executors.newFixedThreadPool(20)) {
            for (var result : pool.invokeAll(calls)) {
                assertThat(result.get()).isEqualTo(202);
            }
        }

        assertThat(count("incident")).isEqualTo(1);
        assertThat(count("alert_raw")).isEqualTo(100);
    }

    @Test
    void 늦게_온_이전_장애의_해제가_새_장애를_닫지_않는다_FR_EVT_07() throws Exception {
        send(alert("firing", "order-api", "2026-12-23T05:00:00Z"));
        send(alert("firing", "order-api", "2026-12-23T06:00:00Z"));
        send(alert("resolved", "order-api", "2026-12-23T05:00:00Z"));

        mockMvc.perform(get("/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].alertResolvedAt").isEmpty())
                .andExpect(jsonPath("$[1].alertResolvedAt").isNotEmpty());
    }

    @Test
    void 인증이_없거나_틀리면_저장하지_않는다_NFR_SEC_04() throws Exception {
        String body = "{\"alerts\":[" + alert("firing", "order-api", "2026-12-23T05:00:00Z") + "]}";
        mockMvc.perform(post("/webhooks/grafana").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/webhooks/grafana").header("Authorization", "Bearer wrong")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());

        assertThat(count("alert_raw")).isZero();
    }

    @Test
    void 없는_장애는_404다() throws Exception {
        mockMvc.perform(get("/incidents/999")).andExpect(status().isNotFound());
    }

    private ResultActions send(String alerts) throws Exception {
        return mockMvc.perform(post("/webhooks/grafana").header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON).content("{\"alerts\":[" + alerts + "]}"));
    }

    private static String alert(String status, String service, String startsAt) {
        return """
                {"status":"%s","labels":{"alertname":"OrderErrorRate","service":"%s","env":"demo"},
                 "startsAt":"%s","endsAt":"0001-01-01T00:00:00Z","fingerprint":"fp-%s"}
                """.formatted(status, service, startsAt, service);
    }

    private long count(String table) {
        return jdbc.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }
}
