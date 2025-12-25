package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import aston.lab.authorizationserver.dto.request.AccountUpdateRequestDto;
import aston.lab.authorizationserver.dto.response.AccountCreateResponseDto;
import aston.lab.authorizationserver.dto.response.AccountResponseDto;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@Tag(name = "AccountController")
public interface AccountController {

    @Operation(
            summary = "EP  Регистрация аккаунта сотрудника администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью "Администратор"
                    зарегистрировать новый аккаунт сотрудника.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                      "status": 400,
                                      "message": "Данные введены некорректно"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 404,
                                                "message": ""
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<AccountCreateResponseDto> createAccount(AccountCreateRequestDto accountCreateRequestDto);

    @Operation(
            summary = "EP  Получение данных об аккаунтах по employeeIds",
            description = """
                    Данный метод позволяет авторизованному пользователю получить данные об аккаунтах по employeeId.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                      "status": 400,
                                      "message": "Данные введены некорректно"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Аккаунт не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<List<AccountResponseDto>> getAccountById(@RequestParam("ids") List<UUID> employeeIds);

    @Operation(
            summary = "EP  Обновление данных аккаунта",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью "Администратор"
                    обновить аккаунт сотрудника.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Аккаунт не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<AccountResponseDto> updateAccount(@RequestBody AccountUpdateRequestDto accountUpdateRequestDto);

}