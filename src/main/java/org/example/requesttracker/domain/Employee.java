package org.example.requesttracker.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
public class Employee {

    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "employee_seq")
//    @SequenceGenerator(name = "employee_seq", sequenceName = "employee_seq", allocationSize = 500)
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    // FetchType.LAZY: не тянуть Department/Position из БД, пока явно не обратились
    // к employee.getDepartment() — важно при выборках заявок пачками
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;

    public Employee(String fullName, Department department, Position position) {
        this.fullName = fullName;
        this.department = department;
        this.position = position;
    }
}
