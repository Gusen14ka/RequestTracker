package org.example.requesttracker.service;

import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.repository.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final RequestRepository requestRepository;

    public ReportService(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    // Все count-запросы этого метода идут в одной read-only транзакции благодаря
    // аннотации на классе — без неё каждый вызов countByStatus открывал бы свою
    public Map<RequestStatus, Long> countByStatus() {
        Map<RequestStatus, Long> result = new LinkedHashMap<>();
        for (RequestStatus status : RequestStatus.values()) {
            result.put(status, requestRepository.countByStatus(status));
        }
        return result;
    }

    public long countOverdue() {
        return requestRepository.countByStatusNotAndDueDateBefore(RequestStatus.DONE, Instant.now());
    }

    public Map<String, Long> countDoneByExecutor() {
        Map<String, Long> unordered = new LinkedHashMap<>();
        for (Object[] row : requestRepository.countDoneGroupedByExecutor()) {
            unordered.put((String) row[0], (Long) row[1]);
        }

        Map<String, Long> ranked = new LinkedHashMap<>();
        unordered.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> ranked.put(e.getKey(), e.getValue()));
        return ranked;
    }
}
