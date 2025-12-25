package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.annotation.FieldExistsClass;
import aston.lab.employeeserver.annotation.ValueInRange;
import aston.lab.employeeserver.controller.EmployeeQueryController;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.dto.response.EmployeePageResponseDto;
import aston.lab.employeeserver.service.EmployeeSearchService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/employees")
public class EmployeeQueryControllerImpl implements EmployeeQueryController {

    private final EmployeeSearchService employeeService;

    @Override
    @GetMapping
    public EmployeePageResponseDto queryEmployees(
            @RequestParam(required = false) String lastName,
            @FieldExistsClass(clazz = Employee.class, regexp = "-", message = "Неподдерживаемое поле сортировки")
            @RequestParam(required = false, defaultValue = "lastName") String sort,
            @Min(value = 1, message = "Номер страницы не должен быть равен '0'")
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @ValueInRange(values = {20, 40, 60}, message = "Неподдерживаемое количество элементов")
            @RequestParam(required = false, defaultValue = "20") Integer size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        return employeeService.searchEmployees(sort, lastName, page, size, role, status);
    }

}
