package org.example.requesttracker.dto;

import jakarta.validation.constraints.NotNull;
import org.example.requesttracker.domain.RequestStatus;

public record ChangeStatusDto(
        @NotNull(message = "Укажите новый статус")
        RequestStatus status
) { }
