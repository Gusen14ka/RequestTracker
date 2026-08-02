package org.example.requesttracker.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.dto.ChangeExecutorDto;
import org.example.requesttracker.dto.ChangeStatusDto;
import org.example.requesttracker.dto.RequestCreateDto;
import org.example.requesttracker.dto.RequestFilter;
import org.example.requesttracker.dto.RequestResponseDto;
import org.example.requesttracker.service.RequestService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requests")
@Tag(name = "Заявки")
public class RequestApiController {

    private final RequestService requestService;

    public RequestApiController(RequestService requestService) {
        this.requestService = requestService;
    }

    @Operation(summary = "Создать заявку")
    @PostMapping
    public ResponseEntity<RequestResponseDto> create(@Valid @RequestBody RequestCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.createRequest(dto));
    }

    @Operation(summary = "Получить заявку по id")
    @GetMapping("/{id}")
    public RequestResponseDto findById(@PathVariable Long id) {
        return requestService.findById(id);
    }

    @Operation(summary = "Список заявок с фильтрацией и пагинацией")
    @GetMapping
    public Page<RequestResponseDto> search(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Long executorId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false, defaultValue = "false") boolean overdueOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        RequestFilter filter = new RequestFilter(status, executorId, departmentId, overdueOnly);
        return requestService.search(filter, pageable);
    }

    @Operation(summary = "Изменить статус заявки")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusDto dto) {
        requestService.changeStatus(id, dto.status());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Изменить исполнителя заявки")
    @PatchMapping("/{id}/executor")
    public ResponseEntity<Void> changeExecutor(@PathVariable Long id, @Valid @RequestBody ChangeExecutorDto dto) {
        requestService.changeExecutor(id, dto.executorId());
        return ResponseEntity.noContent().build();
    }
}
