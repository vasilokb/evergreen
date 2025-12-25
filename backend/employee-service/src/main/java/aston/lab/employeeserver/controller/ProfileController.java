package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.constant.ResponseCode;
import aston.lab.employeeserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.employeeserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.employeeserver.dto.response.SuccessResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Tag(name = "ProfileController", description = "API для работы с профилем сотрудника")
public interface ProfileController {

    @Operation(
            summary = "EP 2.2.6. Получение данных профиля сотрудника",
            description = "Возвращает данные профиля сотрудника по его employeeId"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = ResponseCode.OK,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmployeeProfileResponseDto.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Профиль не найден")
    })
    ResponseEntity<EmployeeProfileResponseDto> getEmployeeProfile(@Parameter(description = "UUID сотрудника") UUID id);

    @Operation(
            summary = "EP 2.2.5 Запрос на редактирование профиля сотрудника через администратора",
            description = "Метод создаёт заявку на изменения данных сотрудника"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Запрос на обновление отправлен",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = SuccessResponseDTO.class)
                    )),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    })
    ResponseEntity<SuccessResponseDTO> sendRequestForUpdate(
            @Parameter(description = "UUID сотрудника") UUID id,
            @RequestPart("user") UpdateEmployeeDataDto updateEmployeeDataDto,
            @RequestPart(value = "photo", required = false) MultipartFile photo);

}
