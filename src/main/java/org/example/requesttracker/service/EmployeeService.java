package org.example.requesttracker.service;

import org.example.requesttracker.dto.DepartmentDto;
import org.example.requesttracker.dto.EmployeeDto;
import org.example.requesttracker.mapper.RequestMapper;
import org.example.requesttracker.repository.DepartmentRepository;
import org.example.requesttracker.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> findAll() {
        return employeeRepository.findAll().stream()
                .map(RequestMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentDto> findAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(d -> new DepartmentDto(d.getId(), d.getName()))
                .toList();
    }
}
