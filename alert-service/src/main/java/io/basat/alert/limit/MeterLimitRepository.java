package io.basat.alert.limit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MeterLimitRepository extends JpaRepository<MeterLimit, UUID> {
}
