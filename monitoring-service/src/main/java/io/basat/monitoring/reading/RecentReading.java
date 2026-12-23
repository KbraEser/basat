package io.basat.monitoring.reading;

import io.basat.monitoring.meter.MeterType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** A stored reading that gives the live page its starting values. */
public record RecentReading(UUID siteId, UUID meterId, String serialNumber, MeterType meterType,
                            Instant measuredAt, BigDecimal energyKwh) {
}
