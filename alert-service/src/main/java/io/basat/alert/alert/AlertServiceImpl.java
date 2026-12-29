package io.basat.alert.alert;

import io.basat.alert.limit.MeterLimit;
import io.basat.alert.limit.MeterLimitRepository;
import io.basat.alert.reading.StoredReading;
import io.basat.alert.rule.ExceedanceTimer;
import io.basat.alert.rule.MeterPower;
import io.basat.alert.rule.RuleType;
import io.basat.alert.rule.ThresholdRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final MeterLimitRepository limitRepository;
    private final AlertRepository alertRepository;
    private final ThresholdRule thresholdRule;
    private final ExceedanceTimer exceedanceTimer;
    private final AlertProperties properties;

    @Override
    @Transactional
    public void check(StoredReading reading, MeterPower power) {

        BigDecimal limitKw = limitRepository.findById(reading.meterId()).map(MeterLimit::getMaxKw).orElse(null);

        boolean exceeded = thresholdRule.isExceeded(power, limitKw);

        Duration exceededFor = exceedanceTimer.update(reading.meterId(),exceeded,reading.measuredAt());

        boolean longEnough = exceededFor.compareTo(properties.openAfter()) >= 0;

        Optional<Alert> active = alertRepository.findByMeterIdAndRuleAndStatusNot(reading.meterId(),RuleType.THRESHOLD,AlertStatus.CLOSED);

        if (exceeded && longEnough && !active.isPresent()) {
            alertRepository.save(new Alert(reading, RuleType.THRESHOLD, power.kw(), limitKw));
            log.info("Alert opened: {} / {} at {} kW, limit {} kW",
                    reading.siteName(), reading.meterName(), power.kw(), limitKw);
        }

        if(!exceeded && active.isPresent()) {
            active.get().close(reading.measuredAt());
            log.info("Alert closed: {} / {} at {} kW", reading.siteName(), reading.meterName(), power.kw());
        }

    }
}
