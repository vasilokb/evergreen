package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.annotation.FieldExistsClass;
import aston.lab.employeeserver.annotation.ValueInRange;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.dto.response.EmployeePageResponseDto;
import aston.lab.employeeserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "EmployeeQueryController", description = "API для получения списка сотрудников")
public interface EmployeeQueryController {

    @Operation(
            summary = "EP 2.2.12 Получение списка сотрудников с возможностью сортировки и фильтрации",
            description = """
                    Позволяет получить список сотрудников с фильтрацией по фамилии, роли, статусу, а также с сортировкой и пагинацией.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список сотрудников успешно получен"),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос. Проверьте параметры",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера. Повторите попытку позже",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    EmployeePageResponseDto queryEmployees(
            @Parameter(description = "Фамилия для фильтрации") @RequestParam(required = false)
            String lastName,
            @FieldExistsClass(clazz = Employee.class, regexp = "-", message = "Неподдерживаемое поле сортировки")
            @Parameter(description = "Поле для сортировки, например - lastName")
            @RequestParam(required = false, defaultValue = "lastName")
            String sort,
            @Parameter(description = "Номер страницы")
            @Min(value = 1, message = "Номер страницы не должен быть равен '0'")
            @RequestParam(required = false, defaultValue = "1")
            Integer page,
            @ValueInRange(values = {20, 40, 60}, message = "Неподдерживаемое количество элементов")
            @RequestParam(required = false, defaultValue = "20")
            Integer size,
            @Parameter(description = "Фильтр по роли сотрудника (admin, operator, creditManager, clientManager)")
            @RequestParam(required = false) String role,
            @Parameter(description = "Фильтр по статусу сотрудника (active, inactive, blocked)")
            @RequestParam(required = false) String status);

}
