package com.employee.repository;

import com.employee.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Employee Repository Tests")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        employee = Employee.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(new BigDecimal("85000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();
    }

    @Test
    @DisplayName("Should save employee successfully")
    void shouldSaveEmployee() {
        Employee saved = employeeRepository.save(employee);

        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isGreaterThan(0);
        assertThat(saved.getName()).isEqualTo("John Doe");
        assertThat(saved.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    @DisplayName("Should find employee by ID")
    void shouldFindEmployeeById() {
        Employee saved = employeeRepository.save(employee);

        Optional<Employee> found = employeeRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should return empty for non-existent ID")
    void shouldReturnEmptyForNonExistentId() {
        Optional<Employee> found = employeeRepository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find all employees")
    void shouldFindAllEmployees() {
        Employee employee2 = Employee.builder()
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .department("HR")
                .position("HR Manager")
                .salary(new BigDecimal("90000.00"))
                .dateOfJoining(LocalDate.of(2022, 6, 1))
                .build();

        employeeRepository.save(employee);
        employeeRepository.save(employee2);

        List<Employee> employees = employeeRepository.findAll();

        assertThat(employees).hasSize(2);
    }

    @Test
    @DisplayName("Should search employees by name (case insensitive)")
    void shouldSearchByNameIgnoreCase() {
        Employee employee2 = Employee.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .department("Finance")
                .position("Analyst")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2023, 3, 1))
                .build();

        employeeRepository.save(employee);
        employeeRepository.save(employee2);

        Page<Employee> result = employeeRepository.findByNameContainingIgnoreCase(
                "doe", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("Should support pagination")
    void shouldSupportPagination() {
        for (int i = 1; i <= 15; i++) {
            employeeRepository.save(Employee.builder()
                    .name("Employee " + i)
                    .email("employee" + i + "@example.com")
                    .department("Engineering")
                    .position("Developer")
                    .salary(new BigDecimal("70000.00"))
                    .dateOfJoining(LocalDate.of(2023, 1, 1))
                    .build());
        }

        Page<Employee> firstPage = employeeRepository.findAll(PageRequest.of(0, 5));
        Page<Employee> secondPage = employeeRepository.findAll(PageRequest.of(1, 5));

        assertThat(firstPage.getContent()).hasSize(5);
        assertThat(secondPage.getContent()).hasSize(5);
        assertThat(firstPage.getTotalElements()).isEqualTo(15);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should support sorting")
    void shouldSupportSorting() {
        employeeRepository.save(Employee.builder()
                .name("Charlie")
                .email("charlie@example.com")
                .department("Engineering")
                .position("Developer")
                .salary(new BigDecimal("80000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 1))
                .build());

        employeeRepository.save(Employee.builder()
                .name("Alice")
                .email("alice@example.com")
                .department("Engineering")
                .position("Developer")
                .salary(new BigDecimal("90000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 1))
                .build());

        employeeRepository.save(Employee.builder()
                .name("Bob")
                .email("bob@example.com")
                .department("Engineering")
                .position("Developer")
                .salary(new BigDecimal("85000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 1))
                .build());

        Page<Employee> sorted = employeeRepository.findAll(
                PageRequest.of(0, 10, Sort.by("name").ascending()));

        assertThat(sorted.getContent().get(0).getName()).isEqualTo("Alice");
        assertThat(sorted.getContent().get(1).getName()).isEqualTo("Bob");
        assertThat(sorted.getContent().get(2).getName()).isEqualTo("Charlie");
    }

    @Test
    @DisplayName("Should update employee")
    void shouldUpdateEmployee() {
        Employee saved = employeeRepository.save(employee);
        saved.setName("John Updated");
        saved.setSalary(new BigDecimal("95000.00"));

        Employee updated = employeeRepository.save(saved);

        assertThat(updated.getName()).isEqualTo("John Updated");
        assertThat(updated.getSalary()).isEqualByComparingTo(new BigDecimal("95000.00"));
    }

    @Test
    @DisplayName("Should delete employee")
    void shouldDeleteEmployee() {
        Employee saved = employeeRepository.save(employee);
        employeeRepository.deleteById(saved.getId());

        Optional<Employee> found = employeeRepository.findById(saved.getId());

        assertThat(found).isEmpty();
    }
}
