package io.basat.alert.rule;

import io.basat.alert.reading.MeterType;
import io.basat.alert.reading.StoredReading;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PowerCalculatorTest {

    private static final Instant START = Instant.parse("2026-12-25T10:00:00Z");
    private static final UUID METER = UUID.randomUUID();

    private final PowerCalculator calculator = new PowerCalculator();

    @Test
    void firstReading_hasNoPowerYet() {
        assertThat(calculator.calculate(reading(METER, 0, "0.4"))).isEmpty();
    }

    @Test
    void secondReading_givesEnergyDividedByElapsedTime() {
        calculator.calculate(reading(METER, 0, "0.4"));

        assertThat(calculator.calculate(reading(METER, 10, "0.4")))
                .contains(new MeterPower(MeterType.ELECTRICITY, new BigDecimal("144.000")));
    }

    @Test
    void repeatedReading_hasNoPower() {
        calculator.calculate(reading(METER, 0, "0.4"));

        assertThat(calculator.calculate(reading(METER, 0, "0.4"))).isEmpty();
    }

    @Test
    void readingAfterAnOutage_hasNoPower() {
        calculator.calculate(reading(METER, 0, "0.4"));

        assertThat(calculator.calculate(reading(METER, 3 * 3600, "0.4"))).isEmpty();
    }

    @Test
    void metersDoNotShareTheirLastReading() {
        calculator.calculate(reading(METER, 0, "0.4"));

        assertThat(calculator.calculate(reading(UUID.randomUUID(), 10, "0.4"))).isEmpty();
    }

    private static StoredReading reading(UUID meterId, long second, String kwh) {
        return new StoredReading(UUID.randomUUID(), UUID.randomUUID(), "Otel", meterId, "Ana Pano", "EM-TEST-001",
                MeterType.ELECTRICITY, START.plusSeconds(second), new BigDecimal(kwh));
    }
}
