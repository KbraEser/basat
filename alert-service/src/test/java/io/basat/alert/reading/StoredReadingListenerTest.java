package io.basat.alert.reading;

import io.basat.alert.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

// "latest" would miss a message sent before the consumer has joined
@SpringBootTest(properties = "spring.kafka.consumer.auto-offset-reset=earliest")
@Import(TestcontainersConfiguration.class)
class StoredReadingListenerTest {

    @MockitoSpyBean
    private StoredReadingListener listener;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.stored-readings-topic}")
    private String topic;

    @Test
    void messageFromMonitoringService_isRead() {
        // same JSON shape monitoring-service publishes
        kafkaTemplate.send(topic, "EM-2024-001", """
                {"tenantId":"438466b3-e9a8-4dcf-b8cd-308fee51ba38","siteId":"8c0f3b0e-bebc-4666-af5a-16c750def441",
                 "siteName":"Antalya Otel","meterId":"6d8c1799-1227-43d9-9a94-ce3f7a3ee29b","meterName":"Ana Pano",
                 "serialNumber":"EM-2024-001","meterType":"ELECTRICITY","measuredAt":"2026-12-24T21:47:10Z","energyKwh":0.2089}
                """).join();

        verify(listener, timeout(15_000)).onReading(new StoredReading(
                UUID.fromString("438466b3-e9a8-4dcf-b8cd-308fee51ba38"), UUID.fromString("8c0f3b0e-bebc-4666-af5a-16c750def441"),
                "Antalya Otel", UUID.fromString("6d8c1799-1227-43d9-9a94-ce3f7a3ee29b"), "Ana Pano", "EM-2024-001",
                MeterType.ELECTRICITY, Instant.parse("2026-12-24T21:47:10Z"), new BigDecimal("0.2089")));
    }
}
