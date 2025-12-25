package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.AccountChangeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDto;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(name = "EmployeeController")
public interface EmployeeController {

    @Operation(
            summary = "EP 2.4 Смена пароля от аккаунта администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью (Администратор) \
                    сменить пароль пользователя
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "OldAndNewPasswordEq",
                                            summary = "Старый и новый пароли совпадают",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Новый пароль не соответствует требованиям, Старый и новый пароли совпадают"
                                                    }
                                                    """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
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
    ResponseEntity<ChangeEmployeePasswordByAdminResponseDto> changeEmployeePasswordByAdmin(
            @Parameter(description = "UUID пользователя") UUID id,
            ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto
    );

    @Operation(
            summary = "EP 2.7 Изменение статуса аккаунта (активен/не активен/заблокирован)",
            description = """
                    Метод для изменения статуса аккаунта пользователя администратором
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "ParameterMissMatch",
                                            summary = "Статус не найден",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Переданный статус не найден"
                                                    }
                                                    """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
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
    ResponseEntity<SuccessResponseDto> changeAccountStatusByAdmin(
            @Parameter(description = "UUID пользователя") UUID id,
            AccountChangeStatusRequestDto changeStatusRequestDto
    );

}
