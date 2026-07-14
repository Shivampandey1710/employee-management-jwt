package com.employee.service;

import com.employee.dto.EmployeeDto;
import com.employee.entity.Employee;
import com.employee.exception.DuplicateResourceException;
import com.employee.exception.ResourceNotFoundException;
import com.employee.mapper.EmployeeMapper;
import com.employee.repository.EmployeeRepository;
import com.employee.serviceImpl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Service Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDto employeeDto;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(new BigDecimal("85000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        employeeDto = EmployeeDto.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(new BigDecimal("85000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();
    }

    @Nested
    @DisplayName("Create Employee Tests")
    class CreateEmployeeTests {

        @Test
        @DisplayName("Should create employee successfully")
        void shouldCreateEmployee() {
            when(employeeRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
            when(employeeMapper.toEntity(any(EmployeeDto.class))).thenReturn(employee);
            when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
            when(employeeMapper.toDto(any(Employee.class))).thenReturn(employeeDto);

            EmployeeDto result = employeeService.createEmployee(employeeDto);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("John Doe");
            assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
            verify(employeeRepository, times(1)).save(any(Employee.class));
        }

        @Test
        @DisplayName("Should throw exception for duplicate email on create")
        void shouldThrowExceptionForDuplicateEmail() {
            when(employeeRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

            assertThatThrownBy(() -> employeeService.createEmployee(employeeDto))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("john.doe@example.com");

            verify(employeeRepository, never()).save(any(Employee.class));
        }
    }

    @Nested
    @DisplayName("Get Employee Tests")
    class GetEmployeeTests {

        @Test
        @DisplayName("Should get employee by ID")
        void shouldGetEmployeeById() {
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(employeeMapper.toDto(employee)).thenReturn(employeeDto);

            EmployeeDto result = employeeService.getEmployeeById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("John Doe");
        }

        @Test
        @DisplayName("Should throw exception when employee not found by ID")
        void shouldThrowExceptionWhenNotFound() {
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.getEmployeeById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Employee not found with id: '999'");
        }

        @Test
        @DisplayName("Should get all employees with pagination")
        void shouldGetAllEmployeesWithPagination() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> employeePage = new PageImpl<>(List.of(employee), pageable, 1);

            when(employeeRepository.findAll(pageable)).thenReturn(employeePage);
            when(employeeMapper.toDto(employee)).thenReturn(employeeDto);

            Page<EmployeeDto> result = employeeService.getAllEmployees(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should return empty page when no employees exist")
        void shouldReturnEmptyPage() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

            when(employeeRepository.findAll(pageable)).thenReturn(emptyPage);

            Page<EmployeeDto> result = employeeService.getAllEmployees(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }
    }

    @Nested
    @DisplayName("Search Employee Tests")
    class SearchEmployeeTests {

        @Test
        @DisplayName("Should search employees by name")
        void shouldSearchEmployeesByName() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> employeePage = new PageImpl<>(List.of(employee), pageable, 1);

            when(employeeRepository.findByNameContainingIgnoreCase(eq("John"), eq(pageable)))
                    .thenReturn(employeePage);
            when(employeeMapper.toDto(employee)).thenReturn(employeeDto);

            Page<EmployeeDto> result = employeeService.searchEmployeesByName("John", pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("John Doe");
        }

        @Test
        @DisplayName("Should return empty results for non-matching search")
        void shouldReturnEmptyForNonMatchingSearch() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

            when(employeeRepository.findByNameContainingIgnoreCase(eq("NonExistent"), eq(pageable)))
                    .thenReturn(emptyPage);

            Page<EmployeeDto> result = employeeService.searchEmployeesByName("NonExistent", pageable);

            assertThat(result.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Update Employee Tests")
    class UpdateEmployeeTests {

        @Test
        @DisplayName("Should update employee successfully")
        void shouldUpdateEmployee() {
            EmployeeDto updateDto = EmployeeDto.builder()
                    .name("John Updated")
                    .email("john.updated@example.com")
                    .department("Engineering")
                    .position("Senior Engineer")
                    .salary(new BigDecimal("105000.00"))
                    .dateOfJoining(LocalDate.of(2023, 1, 15))
                    .build();

            EmployeeDto updatedResultDto = EmployeeDto.builder()
                    .id(1L)
                    .name("John Updated")
                    .email("john.updated@example.com")
                    .department("Engineering")
                    .position("Senior Engineer")
                    .salary(new BigDecimal("105000.00"))
                    .dateOfJoining(LocalDate.of(2023, 1, 15))
                    .build();

            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(employeeRepository.existsByEmailAndIdNot("john.updated@example.com", 1L)).thenReturn(false);
            doNothing().when(employeeMapper).updateEntity(any(Employee.class), any(EmployeeDto.class));
            when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
            when(employeeMapper.toDto(any(Employee.class))).thenReturn(updatedResultDto);

            EmployeeDto result = employeeService.updateEmployee(1L, updateDto);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("John Updated");
            assertThat(result.getSalary()).isEqualByComparingTo(new BigDecimal("105000.00"));
            verify(employeeMapper, times(1)).updateEntity(any(Employee.class), any(EmployeeDto.class));
        }

        @Test
        @DisplayName("Should throw exception when updating non-existent employee")
        void shouldThrowExceptionWhenUpdatingNonExistent() {
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.updateEmployee(999L, employeeDto))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Should throw exception for duplicate email on update")
        void shouldThrowExceptionForDuplicateEmailOnUpdate() {
            EmployeeDto updateDto = EmployeeDto.builder()
                    .email("existing@example.com")
                    .name("John")
                    .department("IT")
                    .position("Dev")
                    .salary(new BigDecimal("50000"))
                    .dateOfJoining(LocalDate.now())
                    .build();

            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(employeeRepository.existsByEmailAndIdNot("existing@example.com", 1L)).thenReturn(true);

            assertThatThrownBy(() -> employeeService.updateEmployee(1L, updateDto))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("existing@example.com");

            verify(employeeRepository, never()).save(any(Employee.class));
        }
    }

    @Nested
    @DisplayName("Delete Employee Tests")
    class DeleteEmployeeTests {

        @Test
        @DisplayName("Should delete employee successfully")
        void shouldDeleteEmployee() {
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            doNothing().when(employeeRepository).delete(employee);

            employeeService.deleteEmployee(1L);

            verify(employeeRepository, times(1)).delete(employee);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existent employee")
        void shouldThrowExceptionWhenDeletingNonExistent() {
            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.deleteEmployee(999L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
