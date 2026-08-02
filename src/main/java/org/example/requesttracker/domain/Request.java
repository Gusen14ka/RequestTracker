package org.example.requesttracker.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "requests",
        indexes = {
                // Под целевой запрос: просроченные заявки конкретного исполнителя
                // в статусе IN_PROGRESS, отсортированные по due_date.
                // Порядок колонок важен: сначала равенство (executor_id, status),
                // затем диапазон/сортировка (due_date).
                @Index(
                        name = "idx_requests_executor_status_duedate",
                        columnList = "executor_id, status, due_date"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Request {

    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "request_seq")
//    @SequenceGenerator(name = "request_seq", sequenceName = "request_seq", allocationSize = 500)
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String number;

    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Employee author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "executor_id", nullable = false)
    private Employee executor;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "due_date", nullable = false)
    private Instant dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    public Request(String number, Instant createdDate, Employee author,
                    Employee executor, String description, Instant dueDate,
                    RequestStatus status) {
        this.number = number;
        this.createdDate = createdDate;
        this.author = author;
        this.executor = executor;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
    }
}
