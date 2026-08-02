package org.example.requesttracker.mapper;

import org.example.requesttracker.domain.Employee;
import org.example.requesttracker.domain.Request;
import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.dto.EmployeeDto;
import org.example.requesttracker.dto.RequestResponseDto;

import java.time.Instant;

public class RequestMapper {

    private RequestMapper() {}

    public static RequestResponseDto toDto(Request request) {
        boolean overdue = request.getStatus() != RequestStatus.DONE
                && request.getDueDate().isBefore(Instant.now());

        return new RequestResponseDto(
                request.getId(),
                request.getNumber(),
                request.getCreatedDate(),
                request.getAuthor().getFullName(),
                request.getExecutor().getId(),
                request.getExecutor().getFullName(),
                request.getExecutor().getDepartment().getName(),
                request.getDescription(),
                request.getDueDate(),
                request.getStatus(),
                overdue
        );
    }

    public static EmployeeDto toDto(Employee employee) {
        return new EmployeeDto(
                employee.getId(),
                employee.getFullName(),
                employee.getDepartment().getName(),
                employee.getPosition().getTitle()
        );
    }
}
