package io.basat.monitoring.reading;

import io.basat.monitoring.meter.Meter;
import io.basat.monitoring.meter.MeterType;
import io.basat.monitoring.site.Site;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** A stored reading with its company, site and meter, so other services need not look them up. */
public record StoredReading(UUID tenantId, UUID siteId, String siteName,
                            UUID meterId, String meterName, String serialNumber, MeterType meterType,
                            Instant measuredAt, BigDecimal energyKwh) {

    static StoredReading of(Meter meter, ReadingMessage message) {
        Site site = meter.getSite();
        return new StoredReading(site.getTenantId(), site.getId(), site.getName(),
                meter.getId(), meter.getName(), meter.getSerialNumber(), meter.getType(),
                message.measuredAt(), message.energyKwh());
    }
}
