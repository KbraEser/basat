package io.basat.alert.rule;

import io.basat.alert.reading.MeterType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ThresholdRuleTest {

    private final ThresholdRule rule = new ThresholdRule();

    // an empty limit column becomes null: the user entered no limit
    @ParameterizedTest(name = "{0} {1} kW, limit {2} -> {3}")
    @CsvSource({
            "ELECTRICITY, 210,    200, true",
            "ELECTRICITY, 150,    200, false",
            "ELECTRICITY, 200,    200, false",
            "ELECTRICITY, 200.00, 200, false",
            "ELECTRICITY, 210,       , false",
            "SOLAR,       210,    200, false"
    })
    void isExceeded_onlyWhenConsumptionIsAboveTheLimit(MeterType type, BigDecimal kw, BigDecimal limitKw, boolean expected) {
        assertThat(rule.isExceeded(new MeterPower(type, kw), limitKw)).isEqualTo(expected);
    }
}
