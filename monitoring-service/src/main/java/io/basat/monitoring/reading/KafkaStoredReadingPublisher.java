package io.basat.monitoring.reading;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class KafkaStoredReadingPublisher implements StoredReadingPublisher {

    private final KafkaTemplate<String, StoredReading> kafkaTemplate;
    private final String topic;

    public KafkaStoredReadingPublisher(ProducerFactory<String, StoredReading> producerFactory,
                                       @Value("${app.kafka.stored-readings-topic}") String topic) {
        this.kafkaTemplate = new KafkaTemplate<>(producerFactory,
                Map.of(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class,
                        "spring.json.add.type.headers", false));
        this.topic = topic;
    }

    @Override
    public void publish(StoredReading reading) {
        kafkaTemplate.send(topic, reading.serialNumber(), reading).join();
    }
}