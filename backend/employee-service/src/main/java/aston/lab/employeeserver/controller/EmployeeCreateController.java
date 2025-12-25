package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.employeeserver.dto.response.CreateEmployeeResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Tag(name = "EmployeeCreateController", description = "API для регистрации сотрудника администрации")
public interface EmployeeCreateController {

    @Operation(
            summary = "EP 2.2.1 Регистрация сотрудника администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью "Администратор" \
                    зарегистрировать нового пользователя (сотрудника или аудитора).
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно зарегистрирован"),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос. Проверьте параметры"),
            @ApiResponse(responseCode = "409", description = "Такой пользователь уже существует"),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера. Повторите попытку позже")
    })
    ResponseEntity<CreateEmployeeResponseDto> createEmployee(
            @RequestPart("user") @Valid CreateEmployeeRequestDto request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile
    ) throws IOException;

}
