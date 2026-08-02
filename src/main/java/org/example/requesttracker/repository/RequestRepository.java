package org.example.requesttracker.repository;

import org.example.requesttracker.domain.Employee;
import org.example.requesttracker.domain.Request;
import org.example.requesttracker.domain.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

// JpaSpecificationExecutor даёт findAll(Specification, Pageable) — используется для
// комбинируемых опциональных фильтров (статус + исполнитель + подразделение + просрочка)
// без раздувания интерфейса derived-методами под каждую комбинацию.
public interface RequestRepository extends JpaRepository<Request, Long>, JpaSpecificationExecutor<Request> {
    

    long countByStatus(RequestStatus status);

    // Count-запрос вместо загрузки всех строк и List::size — на 1М+ строк
    // материализация всей выборки в память ради счётчика неоправданно дорога.
    long countByStatusNotAndDueDateBefore(RequestStatus excludedStatus, Instant now);

    @Query("SELECT r.executor.fullName, COUNT(r) FROM Request r WHERE r.status = org.example.requesttracker.domain.RequestStatus.DONE GROUP BY r.executor.fullName")
    List<Object[]> countDoneGroupedByExecutor();
}
