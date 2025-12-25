package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.response.EmployeeDealsWidgetResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "EmployeeDealsController", description = "Виджет кредитных сделок")
public interface EmployeeDealsController {

    @Operation(
            summary = "EP 8.4 Получение информации о сделках",
            description = "Возвращает виджет кредитных сделок по ИНН клиента")
    ResponseEntity<EmployeeDealsWidgetResponseDto> getDealsWidget(
            @RequestParam String innClient);

}
