package io.basat.alert.alert;

import io.basat.alert.TestcontainersConfiguration;
import io.basat.alert.limit.MeterLimit;
import io.basat.alert.limit.MeterLimitRepository;
import io.basat.alert.reading.MeterType;
import io.basat.alert.reading.StoredReading;
import io.basat.alert.rule.RuleType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class AlertRepositoryTest {

    private static final Instant OPENED = Instant.parse("2026-12-27T11:00:10Z");
    private static final UUID METER = UUID.randomUUID();

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private MeterLimitRepository limitRepository;

    @Test
    void acknowledgedAlert_isStillActive() {
        Alert alert = alertRepository.save(newAlert());
        alert.acknowledge(OPENED.plusSeconds(60));
        alertRepository.flush();

        assertThat(findActive()).contains(alert);
        assertThat(alert.getAcknowledgedAt()).isEqualTo(OPENED.plusSeconds(60));
    }

    @Test
    void closedAlert_isNotActive() {
        Alert alert = alertRepository.save(newAlert());
        alert.close(OPENED.plusSeconds(1200));
        alertRepository.flush();

        assertThat(findActive()).isEmpty();
        assertThat(alert.getClosedAt()).isEqualTo(OPENED.plusSeconds(1200));
    }

    @Test
    void limit_isFoundByItsMeter() {
        limitRepository.saveAndFlush(new MeterLimit(METER, UUID.randomUUID(), new BigDecimal("200")));

        assertThat(limitRepository.findById(METER)).hasValueSatisfying(limit ->
                assertThat(limit.getMaxKw()).isEqualByComparingTo("200"));
    }

    private Optional<Alert> findActive() {
        return alertRepository.findByMeterIdAndRuleAndStatusNot(METER, RuleType.THRESHOLD, AlertStatus.CLOSED);
    }

    private static Alert newAlert() {
        StoredReading reading = new StoredReading(UUID.randomUUID(), UUID.randomUUID(), "Otel", METER, "Ana Pano",
                "EM-TEST-001", MeterType.ELECTRICITY, OPENED, new BigDecimal("0.5833"));
        return new Alert(reading, RuleType.THRESHOLD, new BigDecimal("210"), new BigDecimal("200"));
    }
}
