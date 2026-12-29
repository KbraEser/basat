package io.basat.alert.rule;

import io.basat.alert.reading.MeterType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ThresholdRule {

    /** @param limitKw the limit the user entered; null if none was entered */
    public boolean isExceeded(MeterPower power, BigDecimal limitKw) {
        if (power.meterType() == MeterType.SOLAR) {
            return false;
        }
        if(limitKw == null) {
            return false;
        }
        return power.kw().compareTo(limitKw) > 0;

    }
}
