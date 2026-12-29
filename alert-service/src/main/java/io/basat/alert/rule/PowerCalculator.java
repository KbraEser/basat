package io.basat.alert.rule;

import io.basat.alert.reading.StoredReading;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Works out a meter's power from the time between its last two readings. */
@Component
public class PowerCalculator {

    private static final Duration MAX_GAP = Duration.ofMinutes(2);
    private static final BigDecimal MILLIS_PER_HOUR = BigDecimal.valueOf(3_600_000);

    private final Map<UUID, Instant> lastReadingAt = new ConcurrentHashMap<>();

    /** @return empty if the power cannot be worked out from this reading */
    public Optional<MeterPower> calculate(StoredReading reading) {
        Instant previous = lastReadingAt.put(reading.meterId(), reading.measuredAt());

        if (previous == null) {
            return Optional.empty();
        }

        Duration elapsed = Duration.between(previous, reading.measuredAt());

        if (!elapsed.isPositive() || elapsed.compareTo(MAX_GAP) > 0) {
            return Optional.empty();
        }

        BigDecimal kw = reading.energyKwh()
                .multiply(MILLIS_PER_HOUR)
                .divide(BigDecimal.valueOf(elapsed.toMillis()), 3, RoundingMode.HALF_UP);
        return Optional.of(new MeterPower(reading.meterType(), kw));
    }
}