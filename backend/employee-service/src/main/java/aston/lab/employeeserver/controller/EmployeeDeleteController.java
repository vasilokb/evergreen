package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.request.EmployeeDeletionRequestDto;
import aston.lab.employeeserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.UUID;

@Tag(name = "EmployeeDeleteController", description = "API для удаления данных сотрудника")
public interface EmployeeDeleteController {

    @Operation(
            summary = "EP 2.2.4 Удаление данных сотрудника",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью «Администратор» пометить на \
                    удаление сотрудника.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статус успешно обновлен"),
            @ApiResponse(responseCode = "404", description = "Сотрудник с таким ID не найден",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<Void> deleteEmployee(
            @Parameter(description = "UUID сотрудника", required = true, in = ParameterIn.PATH)
            @PathVariable("id") UUID id,
            @Valid @RequestBody EmployeeDeletionRequestDto employeeDeletionRequestDto
    );

}
