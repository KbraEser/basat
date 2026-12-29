package io.basat.alert.reading;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** A reading as monitoring-service publishes it to the {@code meter.readings.stored} topic. */
public record StoredReading(UUID tenantId, UUID siteId, String siteName,
                            UUID meterId, String meterName, String serialNumber, MeterType meterType,
                            Instant measuredAt, BigDecimal energyKwh) {
}
