package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.employeeserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;

@Tag(name = "EmployeeController", description = "API для получения данных сотрудника")
public interface EmployeeController {

    @Operation(
            summary = "EP 2.2.2 Получение данных сотрудника",
            description = """
                    Данный метод позволяет авторизованному пользователю (сотруднику) с ролью «Администратор»,
                     «Начальник отдела» или «Аудитор» просматривать данные сотрудников, чтобы использовать эту
                      информацию для проверки соответствия, составления отчетов, управления доступом, в планировании
                       и управлении сотрудниками."""
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Данные сотрудника успешно получены",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = EmployeeByIdResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Некорректное запрос. Проверьте параметры",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера. Повторите попытку позже",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Сотрудник с таким ID не найден",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<EmployeeByIdResponseDto> getEmployeeById(
            @Parameter(description = "UUID сотрудника", required = true, in = ParameterIn.PATH)
            @PathVariable("id") UUID id
    );

}
