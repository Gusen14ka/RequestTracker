package org.example.requesttracker.dto;

import org.example.requesttracker.domain.RequestStatus;

public record RequestFilter(
        RequestStatus status,
        Long executorId,
        Long departmentId,
        boolean overdueOnly
) { }
