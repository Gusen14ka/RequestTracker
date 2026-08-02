package org.example.requesttracker.specification;

import jakarta.persistence.criteria.Predicate;
import org.example.requesttracker.domain.Employee;
import org.example.requesttracker.domain.Request;
import org.example.requesttracker.domain.RequestStatus;
import org.example.requesttracker.dto.RequestFilter;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class RequestSpecifications {

    private RequestSpecifications() {
    }

    public static Specification<Request> byFilter(RequestFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            if (filter.executorId() != null) {
                predicates.add(cb.equal(root.get("executor").get("id"), filter.executorId()));
            }

            if (filter.departmentId() != null) {
                predicates.add(cb.equal(root.get("executor").get("department").get("id"), filter.departmentId()));
            }

            if (filter.overdueOnly()) {
                predicates.add(cb.notEqual(root.get("status"), RequestStatus.DONE));
                predicates.add(cb.lessThan(root.get("dueDate"), Instant.now()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
