package aston.lab.employeeserver.service;

import aston.lab.employeeserver.dto.response.EmployeeDealsWidgetResponseDto;

public interface EmployeeDealsService {

    EmployeeDealsWidgetResponseDto getDealsWidget(String innClient);

}
