package io.basat.alert.alert;

import io.basat.alert.reading.StoredReading;
import io.basat.alert.rule.MeterPower;

public interface AlertService {

    /** Opens an alert when the meter goes above its limit and closes it when the meter is back to normal. */
    void check(StoredReading reading, MeterPower power);
}