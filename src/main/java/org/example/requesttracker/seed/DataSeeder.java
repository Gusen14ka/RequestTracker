package org.example.requesttracker.seed;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.requesttracker.domain.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Намеренно не использует @Transactional на уровне метода: при 1М+ строк одна
// транзакция на весь прогон раздувает WAL в Postgres и при сбое посреди работы
// откатывает вообще всё. Вместо этого каждая пачка коммитится отдельной
// транзакцией через TransactionTemplate — при падении на середине теряется
// только последняя незакоммиченная пачка, а не весь прогон.
@Component
public class DataSeeder {

    private static final int BATCH_SIZE = 500;

    @PersistenceContext
    private EntityManager entityManager;

    private final TransactionTemplate transactionTemplate;
    private final Random random = new Random();

    public DataSeeder(PlatformTransactionManager transactionManager) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public void seed(int employeeCount, int requestCount) {
        System.out.println("Заполнение справочников...");
        List<Long> departmentIds = seedDepartments();
        List<Long> positionIds = seedPositions();

        System.out.println("Создание " + employeeCount + " сотрудников...");
        List<Long> employeeIds = seedEmployees(employeeCount, departmentIds, positionIds);

        System.out.println("Создание " + requestCount + " заявок...");
        seedRequests(requestCount, employeeIds);

        System.out.println("Готово.");
    }

    private List<Long> seedDepartments() {
        String[] names = {"IT", "Бухгалтерия", "HR", "Логистика", "Продажи", "Производство"};
        return transactionTemplate.execute(status -> {
            List<Long> ids = new ArrayList<>();
            for (String name : names) {
                Department d = new Department(name);
                entityManager.persist(d);
                ids.add(d.getId());
            }
            return ids;
        });
    }

    private List<Long> seedPositions() {
        String[] titles = {"Инженер", "Менеджер", "Специалист", "Руководитель отдела", "Аналитик"};
        return transactionTemplate.execute(status -> {
            List<Long> ids = new ArrayList<>();
            for (String title : titles) {
                Position p = new Position(title);
                entityManager.persist(p);
                ids.add(p.getId());
            }
            return ids;
        });
    }

    private List<Long> seedEmployees(int count, List<Long> departmentIds, List<Long> positionIds) {
        List<Long> allIds = new ArrayList<>(count);
        int created = 0;
        while (created < count) {
            int chunkSize = Math.min(BATCH_SIZE, count - created);
            List<Long> chunkIds = seedEmployeeChunk(chunkSize, departmentIds, positionIds);
            allIds.addAll(chunkIds);
            created += chunkSize;
        }
        return allIds;
    }

    private List<Long> seedEmployeeChunk(int chunkSize, List<Long> departmentIds, List<Long> positionIds) {
        return transactionTemplate.execute(status -> {
            List<Long> ids = new ArrayList<>(chunkSize);
            for (int i = 0; i < chunkSize; i++) {
                // getReference не идёт в БД — просто прокси-ссылка на существующую строку по id,
                // достаточно для установки FK, не нужно тянуть весь объект
                Department dept = entityManager.getReference(Department.class,
                        departmentIds.get(random.nextInt(departmentIds.size())));
                Position pos = entityManager.getReference(Position.class,
                        positionIds.get(random.nextInt(positionIds.size())));

                Employee e = new Employee("Сотрудник " + (ids.size() + 1), dept, pos);
                entityManager.persist(e);
                ids.add(e.getId());
            }
            entityManager.flush();
            entityManager.clear();
            return ids;
        });
    }

    private void seedRequests(int count, List<Long> employeeIds) {
        int created = 0;
        while (created < count) {
            int chunkSize = Math.min(BATCH_SIZE, count - created);
            seedRequestChunk(chunkSize, created, employeeIds);
            created += chunkSize;
            if (created % 50_000 == 0) {
                System.out.println("  ... " + created + " заявок создано");
            }
        }
    }

    private void seedRequestChunk(int chunkSize, int offset, List<Long> employeeIds) {
        transactionTemplate.executeWithoutResult(status -> {
            for (int i = 0; i < chunkSize; i++) {
                Employee author = entityManager.getReference(Employee.class,
                        employeeIds.get(random.nextInt(employeeIds.size())));
                Employee executor = entityManager.getReference(Employee.class,
                        employeeIds.get(random.nextInt(employeeIds.size())));

                Instant createdDate = Instant.now().minus(Period.ofDays(random.nextInt(180)));
                Instant dueDate = createdDate.plus(Period.ofDays(1 + random.nextInt(30)));
                RequestStatus requestStatus = RequestStatus.values()[random.nextInt(RequestStatus.values().length)];

                Request r = new Request(
                        "REQ-" + (offset + i + 1),
                        createdDate,
                        author,
                        executor,
                        "Тестовая заявка №" + (offset + i + 1),
                        dueDate,
                        requestStatus
                );
                entityManager.persist(r);
            }
            entityManager.flush();
            entityManager.clear();
        });
    }
}
