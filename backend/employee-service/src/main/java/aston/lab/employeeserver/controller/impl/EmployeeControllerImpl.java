package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeeController;
import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.employeeserver.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/employees")
public class EmployeeControllerImpl implements EmployeeController {

    private final EmployeeService employeeService;

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeByIdResponseDto> getEmployeeById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

}
