package io.basat.monitoring.reading;

import io.basat.monitoring.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.KafkaException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class StoredReadingRollbackTest {

    @MockitoBean
    private StoredReadingPublisher storedReadingPublisher;

    @Autowired
    private ReadingService readingService;

    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void cleanUp() {
        jdbcClient.sql("DELETE FROM readings").update();
        jdbcClient.sql("DELETE FROM meters").update();
        jdbcClient.sql("DELETE FROM sites").update();
    }

    @Test
    void failedPublish_leavesNoReading_soTheRetryStartsOver() {
        UUID siteId = jdbcClient.sql("INSERT INTO sites (tenant_id, name, site_type) VALUES (?, 'Otel', 'HOTEL') RETURNING id")
                .param(UUID.randomUUID()).query(UUID.class).single();
        jdbcClient.sql("INSERT INTO meters (site_id, name, serial_number, meter_type) VALUES (?, 'Ana Pano', 'EM-TEST-001', 'ELECTRICITY')")
                .param(siteId).update();
        doThrow(new KafkaException("broker unreachable")).when(storedReadingPublisher).publish(any());

        assertThatThrownBy(() -> readingService.store(new ReadingMessage("EM-TEST-001",
                Instant.parse("2026-11-09T10:15:00Z"), new BigDecimal("0.4")))).isInstanceOf(KafkaException.class);

        assertThat(jdbcClient.sql("SELECT count(*) FROM readings").query(Long.class).single()).isZero();
    }
}
