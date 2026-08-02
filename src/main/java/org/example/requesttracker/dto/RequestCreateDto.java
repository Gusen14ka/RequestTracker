package org.example.requesttracker.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record RequestCreateDto(
        @NotNull(message = "Укажите автора заявки")
        Long authorId,

        @NotNull(message = "Укажите исполнителя")
        Long executorId,

        @NotBlank(message = "Описание не может быть пустым")
        String description,

        @NotNull(message = "Укажите срок выполнения")
        @Future(message = "Срок выполнения должен быть в будущем")
        Instant dueDate
) { }
