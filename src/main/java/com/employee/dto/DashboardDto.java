package com.employee.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardDto {

    private long totalEmployees;
    private long activeEmployees;
    private long inactiveEmployees;
    private BigDecimal averageSalary;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private Map<String, Long> departmentDistribution;
    private Map<String, BigDecimal> departmentAverageSalary;
    private List<EmployeeDto> latestEmployees;
    private List<String> departments;
}
