package org.example.requesttracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Отдельный DTO для создания "запроса" из Web'а
// timeZone отдельно заполняет сам браузер
public record RequestCreateFormDto(
        @NotNull(message = "Укажите автора заявки")
        Long authorId,

        @NotNull(message = "Укажите исполнителя")
        Long executorId,

        @NotBlank(message = "Описание не может быть пустым")
        String description,

        @NotBlank(message = "Укажите срок выполнения")
        String dueDateLocal,

        String timeZone
) { }