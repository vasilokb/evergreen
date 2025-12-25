package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Tag(name = "ProfileController")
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
    })
    ResponseEntity<EmployeeProfileResponseDto> getEmployeeProfile(@Parameter(description = "UUID сотрудника") UUID id);

    @Operation(
            summary = "EP 2.2.9 Смена пароля от аккаунта сотрудника",
            description = "Данный метод позволяет авторизованному пользователю сменить пароля от аккаунта сотрудника"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
    })
    ResponseEntity<SuccessResponseDTO> changePassword(
            @Parameter(hidden = true) AuthenticationFacade authentication,
            ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto
    );

    @Operation(
            summary = "EP 2.2.5 Запрос на редактирование профиля сотрудника через администратора",
            description = "Метод создаёт заявку на изменения данных сотрудника"
    )
    ResponseEntity<SuccessResponseDTO> sendRequestForUpdate(
            @Parameter(description = "UUID сотрудника") UUID id,
            UpdateEmployeeDataDto updateEmployeeDataDto,
            MultipartFile photo
    );

}
