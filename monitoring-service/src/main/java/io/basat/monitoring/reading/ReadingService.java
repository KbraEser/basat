package io.basat.monitoring.reading;

import java.util.List;
import java.util.UUID;

/** Stores readings that arrive from Kafka. */
public interface ReadingService {

    /**
     * Stores the reading for the meter with the message's serial number.
     * A repeated reading (same meter and time) is skipped, not failed.
     *
     * @throws UnknownMeterException if no meter has the message's serial number
     */
    void store(ReadingMessage message);

    /** The last 30 readings of each of the company's meters, however old, oldest first. */
    List<RecentReading> findRecent(UUID tenantId);
}
