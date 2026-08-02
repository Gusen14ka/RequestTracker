package org.example.requesttracker.service;

import org.example.requesttracker.domain.Employee;
import org.example.requesttracker.domain.Request;
import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.dto.RequestCreateDto;
import org.example.requesttracker.dto.RequestFilter;
import org.example.requesttracker.dto.RequestResponseDto;
import org.example.requesttracker.exception.EmployeeNotFoundException;
import org.example.requesttracker.exception.InvalidStatusTransitionException;
import org.example.requesttracker.exception.RequestNotFoundException;
import org.example.requesttracker.mapper.RequestMapper;
import org.example.requesttracker.repository.EmployeeRepository;
import org.example.requesttracker.repository.RequestRepository;
import org.example.requesttracker.specification.RequestSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RequestService {

    private final RequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;

    public RequestService(RequestRepository requestRepository, EmployeeRepository employeeRepository) {
        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public RequestResponseDto createRequest(RequestCreateDto dto) {
        Employee author = employeeRepository.findById(dto.authorId())
                .orElseThrow(() -> new EmployeeNotFoundException(dto.authorId()));
        Employee executor = employeeRepository.findById(dto.executorId())
                .orElseThrow(() -> new EmployeeNotFoundException(dto.executorId()));

        Request request = new Request(
                generateNumber(),
                Instant.now(),
                author,
                executor,
                dto.description(),
                dto.dueDate(),
                RequestStatus.NEW
        );

        return RequestMapper.toDto(requestRepository.save(request));
    }

    // Смена статуса — граница транзакции здесь, а не в отдельных вызовах repository,
    // чтобы чтение и запись заявки были одной атомарной операцией. Явный save() не нужен:
    // request остаётся managed-сущностью до конца метода, Hibernate сам применит
    // изменение status при коммите (dirty checking).
    @Transactional
    public void changeStatus(Long requestId, RequestStatus newStatus) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        if (!request.getStatus().canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(request.getStatus(), newStatus);
        }
        request.setStatus(newStatus);
    }

    @Transactional
    public void changeExecutor(Long requestId, Long newExecutorId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));
        Employee newExecutor = employeeRepository.findById(newExecutorId)
                .orElseThrow(() -> new EmployeeNotFoundException(newExecutorId));

        request.setExecutor(newExecutor);
    }

    @Transactional(readOnly = true)
    public Page<RequestResponseDto> search(RequestFilter filter, Pageable pageable) {
        return requestRepository.findAll(RequestSpecifications.byFilter(filter), pageable)
                .map(RequestMapper::toDto);
    }

    @Transactional(readOnly = true)
    public RequestResponseDto findById(Long id) {
        return requestRepository.findById(id)
                .map(RequestMapper::toDto)
                .orElseThrow(() -> new RequestNotFoundException(id));
    }

    private String generateNumber() {
        return "REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
