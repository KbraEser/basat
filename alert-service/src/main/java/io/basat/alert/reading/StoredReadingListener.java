package io.basat.alert.reading;

import io.basat.alert.alert.AlertService;
import io.basat.alert.rule.PowerCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StoredReadingListener {

    private final PowerCalculator powerCalculator;
    private final AlertService alertService;

    @KafkaListener(topics = "${app.kafka.stored-readings-topic}")
    public void onReading(StoredReading reading) {
        powerCalculator.calculate(reading).ifPresent(power -> alertService.check(reading, power));
    }
}
