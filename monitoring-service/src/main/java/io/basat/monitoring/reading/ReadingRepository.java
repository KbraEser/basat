package io.basat.monitoring.reading;

import io.basat.monitoring.meter.MeterType;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/**
 * Stores meter readings with plain SQL. Readings are many, small and never updated,
 * so they skip JPA's entity tracking.
 */
@Repository
@RequiredArgsConstructor
public class ReadingRepository {

    private final JdbcClient jdbcClient;

    /** @return {@code true} if stored, {@code false} if this meter already had a reading at that time */
    public boolean save(UUID meterId, Instant measuredAt, BigDecimal energyKwh) {
        int inserted = jdbcClient.sql("""
                        INSERT INTO readings (meter_id, measured_at, energy_kwh)
                        VALUES (:meterId, :measuredAt, :energyKwh)
                        ON CONFLICT (meter_id, measured_at) DO NOTHING
                        """)
                .param("meterId", meterId)
                .param("measuredAt", OffsetDateTime.ofInstant(measuredAt, ZoneOffset.UTC))
                .param("energyKwh", energyKwh)
                .update();
        return inserted == 1;
    }

    /** The last 30 readings of each of the company's meters, however old, oldest first. */
    public List<RecentReading> findRecent(UUID tenantId) {
        return jdbcClient.sql("""
                        SELECT s.id AS site_id, m.id AS meter_id, m.serial_number, m.meter_type,
                               r.measured_at, r.energy_kwh
                        FROM sites s
                        JOIN meters m ON m.site_id = s.id
                        CROSS JOIN LATERAL (
                            SELECT measured_at, energy_kwh
                            FROM readings
                            WHERE meter_id = m.id
                            ORDER BY measured_at DESC
                            LIMIT 30
                        ) r
                        WHERE s.tenant_id = :tenantId
                        ORDER BY r.measured_at
                        """)
                .param("tenantId", tenantId)
                .query((rs, rowNum) -> new RecentReading(
                        rs.getObject("site_id", UUID.class),
                        rs.getObject("meter_id", UUID.class),
                        rs.getString("serial_number"),
                        MeterType.valueOf(rs.getString("meter_type")),
                        rs.getObject("measured_at", OffsetDateTime.class).toInstant(),
                        rs.getBigDecimal("energy_kwh")))
                .list();
    }
}
