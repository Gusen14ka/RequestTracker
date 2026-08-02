package org.example.requesttracker.dto;

public record EmployeeDto(
        Long id,
        String fullName,
        String departmentName,
        String positionTitle
) { }
