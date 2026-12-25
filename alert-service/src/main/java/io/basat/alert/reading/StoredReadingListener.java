package io.basat.alert.reading;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StoredReadingListener {

    @KafkaListener(topics = "${app.kafka.stored-readings-topic}")
    public void onReading(StoredReading reading) {
        log.info("Reading of {} / {}: {} kWh", reading.siteName(), reading.meterName(), reading.energyKwh());
    }
}
