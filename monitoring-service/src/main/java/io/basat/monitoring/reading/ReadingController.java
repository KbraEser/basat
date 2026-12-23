package io.basat.monitoring.reading;

import io.basat.monitoring.common.ApiResponse;
import io.basat.monitoring.common.TokenClaims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Readings", description = "Latest readings for the live page")
@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @Operation(summary = "Last 30 readings of each meter",
            description = "All meters of the company, however old the readings are, oldest first. New readings then arrive over WebSocket.")
    @GetMapping("/recent")
    public ApiResponse<List<RecentReading>> getRecent(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.of(readingService.findRecent(TokenClaims.tenantId(jwt)));
    }
}
