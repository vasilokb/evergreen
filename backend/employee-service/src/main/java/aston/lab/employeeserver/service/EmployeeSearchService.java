package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.response.EmployeePageResponseDto;

public interface EmployeeSearchService {

    EmployeePageResponseDto searchEmployees(String sort, String lastName, Integer page, Integer size,
                                                              String role, String status);

}
