package org.example.requesttracker.controller.web;

import jakarta.validation.Valid;
import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.dto.RequestCreateFormDto;
import org.example.requesttracker.dto.RequestCreateDto;
import org.example.requesttracker.dto.RequestFilter;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.example.requesttracker.service.EmployeeService;
import org.example.requesttracker.service.RequestService;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Controller
public class RequestWebController {

    private final RequestService requestService;
    private final EmployeeService employeeService;

    private static final DateTimeFormatter HTML_DATETIME_LOCAL
            = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public RequestWebController(RequestService requestService, EmployeeService employeeService) {
        this.requestService = requestService;
        this.employeeService = employeeService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/requests";
    }

    @GetMapping("/requests")
    public String list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Long executorId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false, defaultValue = "false") boolean overdueOnly,
            @PageableDefault(size = 20) Pageable pageable,
            Model model) {

        RequestFilter filter = new RequestFilter(status, executorId, departmentId, overdueOnly);

        model.addAttribute("page", requestService.search(filter, pageable));
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("employees", employeeService.findAll());
        model.addAttribute("departments", employeeService.findAllDepartments());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedExecutorId", executorId);
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("overdueOnly", overdueOnly);

        return "requests/list";
    }

    @GetMapping("/requests/new")
    public String createForm(Model model) {
        model.addAttribute("employees", employeeService.findAll());
        model.addAttribute("requestCreateDto", new RequestCreateFormDto(null, null, "", "", ""));
        return "requests/create";
    }

    @PostMapping("/requests")
    public String create(@Valid @ModelAttribute("requestCreateDto") RequestCreateFormDto form,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employees", employeeService.findAll());
            return "requests/create";
        }

        Instant dueDate = resolveDueDate(form.dueDateLocal(), form.timeZone());
        if (dueDate.isBefore(Instant.now().plus(1, ChronoUnit.MINUTES))) {
            bindingResult.rejectValue("dueDateLocal", "future", "Срок выполнения должен быть в будущем");
            model.addAttribute("employees", employeeService.findAll());
            return "requests/create";
        }

        RequestCreateDto dto = new RequestCreateDto(form.authorId(), form.executorId(), form.description(), dueDate);
        requestService.createRequest(dto);
        return "redirect:/requests";
    }


    @PostMapping("/requests/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam RequestStatus status) {
        requestService.changeStatus(id, status);
        return "redirect:/requests";
    }

    // Собирает Instant из "голого" локального времени формы и IANA-зоны,
    // которую браузер передал сам через JS (Intl.DateTimeFormat().resolvedOptions().timeZone).
    // Если JS отключён и зона не пришла — используем зону сервера как запасной вариант.
    private Instant resolveDueDate(String dueDateLocal, String timeZone) {
        ZoneId zone;
        try {
            zone = (timeZone == null || timeZone.isBlank()) ? ZoneId.systemDefault() : ZoneId.of(timeZone);
        } catch (DateTimeException e) {
            zone = ZoneId.systemDefault();
        }
        return LocalDateTime.parse(dueDateLocal, HTML_DATETIME_LOCAL).atZone(zone).toInstant();
    }
}
