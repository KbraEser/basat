package io.basat.alert.rule;

import io.basat.alert.reading.MeterType;

import java.math.BigDecimal;

public record MeterPower(MeterType meterType, BigDecimal kw) {
}
