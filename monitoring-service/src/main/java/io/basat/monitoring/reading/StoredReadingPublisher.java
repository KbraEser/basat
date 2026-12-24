package io.basat.monitoring.reading;

/** Tells other services that a reading has been stored. */
public interface StoredReadingPublisher {

    /** Returns only after the reading has been handed over; throws if that fails. */
    void publish(StoredReading reading);
}