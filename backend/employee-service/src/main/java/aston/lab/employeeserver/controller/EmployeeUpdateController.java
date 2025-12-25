package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import aston.lab.employeeserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

@Tag(name = "EmployeeUpdateController", description = "API для редактирования данных сотрудника")
public interface EmployeeUpdateController {

    @Operation(
            summary = "EP 2.2.2 Редактирование данных сотрудника",
            description = """
                    Позволяет авторизованному пользователю обновлять данные сотрудника и/или загружать новую фотографию.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Данные сотрудника успешно обновлены"),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос. Проверьте параметры",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Ошибка сервера. Повторите попытку позже",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<EmployeeUpdateResponseDto> updateEmployee(
            @Parameter(description = "UUID сотрудника", required = true, in = ParameterIn.PATH)
            @PathVariable("id") UUID employeeId,
            @RequestPart(value = "user") @Valid EmployeeUpdateRequestDto request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) throws IOException;

}
