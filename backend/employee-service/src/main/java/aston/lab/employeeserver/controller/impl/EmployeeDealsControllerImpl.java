package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeeDealsController;
import aston.lab.employeeserver.dto.response.EmployeeDealsWidgetResponseDto;
import aston.lab.employeeserver.service.EmployeeDealsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1.0/employee/deals")
@RequiredArgsConstructor
public class EmployeeDealsControllerImpl implements EmployeeDealsController {

    private final EmployeeDealsService employeeDealsService;

    @Override
    @GetMapping
    public ResponseEntity<EmployeeDealsWidgetResponseDto> getDealsWidget(@RequestParam String innClient) {
        EmployeeDealsWidgetResponseDto responseDto = employeeDealsService.getDealsWidget(innClient);
        return ResponseEntity.ok(responseDto);
    }

}
