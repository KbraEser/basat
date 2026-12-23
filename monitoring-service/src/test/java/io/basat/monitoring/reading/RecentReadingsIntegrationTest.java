package io.basat.monitoring.reading;

import io.basat.monitoring.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RecentReadingsIntegrationTest {

    private final UUID companyId = UUID.randomUUID();
    private final UUID siteId = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private ReadingRepository readingRepository;

    @BeforeEach
    void createReadings() {
        UUID meterId = UUID.randomUUID();
        jdbcClient.sql("INSERT INTO sites (id, tenant_id, name, site_type) VALUES (?, ?, 'Otel', 'HOTEL')").params(siteId, companyId).update();
        jdbcClient.sql("INSERT INTO meters (id, site_id, name, serial_number, meter_type) VALUES (?, ?, 'Pano', 'EM-TEST-001', 'ELECTRICITY')")
                .params(meterId, siteId).update();
        Instant now = Instant.now();
        readingRepository.save(meterId, now.minusSeconds(10), new BigDecimal("0.3"));
        readingRepository.save(meterId, now.minusSeconds(20), new BigDecimal("0.2"));
        readingRepository.save(meterId, now.minusSeconds(36000), new BigDecimal("0.1"));
    }

    @AfterEach
    void cleanUp() {
        jdbcClient.sql("DELETE FROM readings").update();
        jdbcClient.sql("DELETE FROM meters").update();
        jdbcClient.sql("DELETE FROM sites").update();
    }

    @Test
    void recent_returnsOldReadingsToo_oldestFirst() throws Exception {
        mockMvc.perform(get("/api/readings/recent").with(tokenFor(companyId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].energyKwh").value(0.1))
                .andExpect(jsonPath("$.data[2].energyKwh").value(0.3))
                .andExpect(jsonPath("$.data[0].siteId").value(siteId.toString()));
    }

    @Test
    void recent_hidesOtherCompanysReadings() throws Exception {
        mockMvc.perform(get("/api/readings/recent").with(tokenFor(UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void recent_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/readings/recent")).andExpect(status().isUnauthorized());
    }

    private static JwtRequestPostProcessor tokenFor(UUID tenantId) {
        return jwt().jwt(token -> token.claim("tenantId", tenantId.toString()));
    }
}
