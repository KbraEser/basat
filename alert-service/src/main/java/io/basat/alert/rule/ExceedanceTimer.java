package io.basat.alert.rule;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Remembers since when each meter has been above its limit. */
@Component
public class ExceedanceTimer {

    private final Map<UUID, Instant> exceededSince = new ConcurrentHashMap<>();

    /** @return how long the meter has been above its limit without a break */
    public Duration update(UUID meterId, boolean exceeded, Instant measuredAt) {
        if ( !exceeded ) {
            exceededSince.remove(meterId);
            return Duration.ZERO;
        }

        Instant since = exceededSince.computeIfAbsent(meterId, id -> measuredAt);
        return Duration.between( since , measuredAt );
    }
}