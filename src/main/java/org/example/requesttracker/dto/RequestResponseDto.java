package org.example.requesttracker.dto;

import org.example.requesttracker.domain.RequestStatus;

import java.time.Instant;

public record RequestResponseDto(
        Long id,
        String number,
        Instant createdDate,
        String authorName,
        Long executorId,
        String executorName,
        String departmentName,
        String description,
        Instant dueDate,
        RequestStatus status,
        boolean overdue
) { }
