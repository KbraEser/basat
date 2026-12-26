package io.basat.alert.limit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "meter_limits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MeterLimit {

    @Id
    private UUID meterId;

    @Column(nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private BigDecimal maxKw;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public MeterLimit(UUID meterId, UUID tenantId, BigDecimal maxKw) {
        this.meterId = meterId;
        this.tenantId = tenantId;
        this.maxKw = maxKw;
    }

    public void changeTo(BigDecimal maxKw) {
        this.maxKw = maxKw;
    }
}
