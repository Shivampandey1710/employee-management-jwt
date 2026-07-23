package com.employee.repository;

import com.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    // --- Existing queries (preserved) ---
    Page<Employee> findByNameContainingIgnoreCase(String name, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    // --- Active-aware queries ---
    Page<Employee> findByActiveTrue(Pageable pageable);

    Page<Employee> findByActiveFalse(Pageable pageable);

    Page<Employee> findByActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<Employee> findByIdAndActiveTrue(Long id);

    long countByActiveTrue();

    long countByActiveFalse();

    // --- Department statistics ---
    @Query("SELECT e.department, COUNT(e) FROM Employee e WHERE e.active = true GROUP BY e.department ORDER BY COUNT(e) DESC")
    List<Object[]> countByDepartment();

    // --- Salary statistics ---
    @Query("SELECT AVG(e.salary), MIN(e.salary), MAX(e.salary) FROM Employee e WHERE e.active = true")
    Object[] getSalaryStatistics();

    @Query("SELECT e.department, AVG(e.salary) FROM Employee e WHERE e.active = true GROUP BY e.department ORDER BY AVG(e.salary) DESC")
    List<Object[]> getAverageSalaryByDepartment();

    // --- Latest employees ---
    List<Employee> findTop5ByActiveTrueOrderByCreatedAtDesc();

    // --- Advanced search ---
    @Query("SELECT e FROM Employee e WHERE e.active = true " +
            "AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND (:email IS NULL OR LOWER(e.email) LIKE LOWER(CONCAT('%', :email, '%'))) " +
            "AND (:department IS NULL OR e.department = :department) " +
            "AND (:position IS NULL OR LOWER(e.position) LIKE LOWER(CONCAT('%', :position, '%'))) " +
            "AND (:minSalary IS NULL OR e.salary >= :minSalary) " +
            "AND (:maxSalary IS NULL OR e.salary <= :maxSalary)")
    Page<Employee> advancedSearch(
            @Param("name") String name,
            @Param("email") String email,
            @Param("department") String department,
            @Param("position") String position,
            @Param("minSalary") BigDecimal minSalary,
            @Param("maxSalary") BigDecimal maxSalary,
            Pageable pageable);

    // --- Bulk operations ---
    List<Employee> findByIdIn(List<Long> ids);

    // --- Department list ---
    @Query("SELECT DISTINCT e.department FROM Employee e WHERE e.active = true ORDER BY e.department")
    List<String> findDistinctDepartments();
}
