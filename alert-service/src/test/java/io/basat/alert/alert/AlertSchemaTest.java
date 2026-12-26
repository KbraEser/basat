package io.basat.alert.alert;

import io.basat.alert.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class AlertSchemaTest {

    private static final UUID METER = UUID.randomUUID();

    @Autowired
    private JdbcClient jdbc;

    @Test
    void meterWithAnActiveAlert_cannotGetASecondOne() {
        insertAlert("ACKNOWLEDGED");

        assertThatThrownBy(() -> insertAlert("OPEN")).isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void meterWhoseAlertIsClosed_canGetANewOne() {
        insertAlert("CLOSED");

        assertThatCode(() -> insertAlert("OPEN")).doesNotThrowAnyException();
    }

    private void insertAlert(String status) {
        jdbc.sql("""
                        INSERT INTO alerts (tenant_id, site_id, site_name, meter_id, meter_name, rule, status, power_kw, limit_kw, opened_at)
                        VALUES (gen_random_uuid(), gen_random_uuid(), 'Otel', :meterId, 'Ana Pano', 'THRESHOLD', :status, 210, 200, now())
                        """)
                .param("meterId", METER)
                .param("status", status)
                .update();
    }
}
