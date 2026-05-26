package com.dataflare.event.api;

import com.dataflare.event.application.FlaringEventCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FlaringEventRequest(
    @NotNull
    UUID unitId,
    @NotNull
    UUID equipmentId,
    @NotNull
    UUID reasonId,
    @NotNull
    Instant occurredAt,
    @NotNull
    @DecimalMin(value = "0.001")
    BigDecimal burnedVolume,
    @NotBlank
    @Size(max = 2000)
    String description
) {
    public FlaringEventCommand toCommand() {
        return new FlaringEventCommand(unitId, equipmentId, reasonId, occurredAt, burnedVolume, description);
    }
}