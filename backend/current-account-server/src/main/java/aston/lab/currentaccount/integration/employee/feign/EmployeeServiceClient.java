package aston.lab.currentaccount.integration.employee.feign;

import aston.lab.currentaccount.integration.employee.dto.EmployeeDivisionCodeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(
        name = "${feign.clients.employee-service.name}"
)
public interface EmployeeServiceClient {

    @GetMapping("/api/v1.0/employee-service/employees/{employeeId}")
    EmployeeDivisionCodeDto getEmployeeDivisionCode(
            @PathVariable UUID employeeId
    );
}