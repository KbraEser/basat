package io.basat.alert.alert;

import io.basat.alert.reading.StoredReading;
import io.basat.alert.rule.RuleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alerts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false, updatable = false)
    private UUID siteId;

    @Column(nullable = false, updatable = false)
    private String siteName;

    @Column(nullable = false, updatable = false)
    private UUID meterId;

    @Column(nullable = false, updatable = false)
    private String meterName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private RuleType rule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status;

    @Column(nullable = false, updatable = false)
    private BigDecimal powerKw;

    @Column(nullable = false, updatable = false)
    private BigDecimal limitKw;

    @Column(nullable = false, updatable = false)
    private Instant openedAt;

    private Instant acknowledgedAt;

    private Instant closedAt;

    public Alert(StoredReading reading, RuleType rule, BigDecimal powerKw, BigDecimal limitKw) {
        this.tenantId = reading.tenantId();
        this.siteId = reading.siteId();
        this.siteName = reading.siteName();
        this.meterId = reading.meterId();
        this.meterName = reading.meterName();
        this.rule = rule;
        this.status = AlertStatus.OPEN;
        this.powerKw = powerKw;
        this.limitKw = limitKw;
        this.openedAt = reading.measuredAt();
    }

    public void acknowledge(Instant at) {
        this.status = AlertStatus.ACKNOWLEDGED;
        this.acknowledgedAt = at;
    }

    public void close(Instant at) {
        this.status = AlertStatus.CLOSED;
        this.closedAt = at;
    }
}
