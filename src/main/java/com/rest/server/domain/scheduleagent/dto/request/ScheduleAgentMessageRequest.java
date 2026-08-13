package com.rest.server.domain.scheduleagent.dto.request;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ScheduleAgentMessageRequest(
        @NotNull UUID sessionId,
        @NotBlank @Size(max = 4_000) String message,
        @NotNull @Valid CurrentWeekSnapshot currentWeek) {

    public record CurrentWeekSnapshot(
            @NotNull LocalDate start,
            @NotNull LocalDate end,
            @NotNull @Size(max = 50) List<@Valid ScheduleRow> rows) {
    }

    public record ScheduleRow(
            @Size(max = 10) String date,
            @Size(max = 100) String algorithm,
            @Size(max = 200) String title,
            @Size(max = 2_000) String url) {
    }
}
