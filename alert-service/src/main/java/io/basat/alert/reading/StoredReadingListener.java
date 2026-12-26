package io.basat.alert.reading;

import io.basat.alert.rule.PowerCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StoredReadingListener {

    private final PowerCalculator powerCalculator;

    @KafkaListener(topics = "${app.kafka.stored-readings-topic}")
    public void onReading(StoredReading reading) {
        powerCalculator.calculate(reading).ifPresent(power ->
                log.info("Power of {} / {}: {} kW", reading.siteName(), reading.meterName(), power.kw()));
    }
}