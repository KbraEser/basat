package io.basat.alert.alert;

import io.basat.alert.TestcontainersConfiguration;
import io.basat.alert.limit.MeterLimit;
import io.basat.alert.limit.MeterLimitRepository;
import io.basat.alert.reading.MeterType;
import io.basat.alert.reading.StoredReading;
import io.basat.alert.rule.MeterPower;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
// not @Transactional: that would hide a missing transaction in the service
@Import(TestcontainersConfiguration.class)
class AlertServiceIntegrationTest {

    private static final Instant START = Instant.parse("2026-12-27T11:00:00Z");

    private final UUID meterId = UUID.randomUUID();

    @Autowired
    private AlertService alertService;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private MeterLimitRepository limitRepository;

    @AfterEach
    void cleanUp() {
        alertRepository.deleteAll();
        limitRepository.deleteAll();
    }

    @Test
    void powerAboveTheLimitForAMinute_opensOneAlertAndClosesItWhenBackToNormal() {
        limitRepository.save(new MeterLimit(meterId, UUID.randomUUID(), new BigDecimal("200")));

        check(0, "210");
        check(10, "190");
        check(20, "215");
        check(50, "220");
        assertThat(alertRepository.findAll()).isEmpty();

        check(80, "218");
        check(90, "230");
        assertThat(alertRepository.findAll()).singleElement().satisfies(alert -> {
            assertThat(alert.getStatus()).isEqualTo(AlertStatus.OPEN);
            assertThat(alert.getPowerKw()).isEqualByComparingTo("218");
            assertThat(alert.getOpenedAt()).isEqualTo(START.plusSeconds(80));
        });

        check(100, "180");
        assertThat(alertRepository.findAll()).singleElement().satisfies(alert -> {
            assertThat(alert.getStatus()).isEqualTo(AlertStatus.CLOSED);
            assertThat(alert.getClosedAt()).isEqualTo(START.plusSeconds(100));
        });
    }

    @Test
    void meterWithoutALimit_neverOpensAnAlert() {
        check(0, "9999");
        check(120, "9999");

        assertThat(alertRepository.findAll()).isEmpty();
    }

    private void check(long second, String kw) {
        StoredReading reading = new StoredReading(UUID.randomUUID(), UUID.randomUUID(), "Otel", meterId, "Ana Pano",
                "EM-TEST-001", MeterType.ELECTRICITY, START.plusSeconds(second), new BigDecimal("0.5"));
        alertService.check(reading, new MeterPower(MeterType.ELECTRICITY, new BigDecimal(kw)));
    }
}
