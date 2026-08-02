package org.example.requesttracker.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeExecutorDto(
        @NotNull(message = "Укажите нового исполнителя")
        Long executorId
) { }
