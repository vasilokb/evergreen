package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.CustomHttpHeaders;
import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.request.RoleChangeRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.LogoutResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDto;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@Tag(name = "AuthController")
public interface AuthController {

    @Operation(
            summary = "EP 2.1 Авторизация по логину и паролю",
            description = "Метод позволяет пользователю авторизоваться по логину и паролю",
            parameters = {
                    @Parameter(
                            name = CustomHttpHeaders.X_ACCOUNT_IP,
                            description = "IP-адрес сотрудника",
                            in = ParameterIn.HEADER,
                            required = true
                    ),
                    @Parameter(
                            name = CustomHttpHeaders.X_DEVICE_ID,
                            description = "Идентификатор устройства",
                            in = ParameterIn.HEADER,
                            required = true
                    ),
                    @Parameter(
                            name = HttpHeaders.USER_AGENT,
                            description = "Информация о браузере и операционной системе пользователя",
                            in = ParameterIn.HEADER,
                            required = true
                    )
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = ResponseCode.OK,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "InvalidLoginOrPassword",
                                            summary = "Неверный логин или пароль",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Неверный логин или пароль"
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "X-Account-IP",
                                            summary = "Некорректный заголовок X-Account-IP",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Заголовок 'X-Account-IP' пропущен или пуст"
                                                    }"""
                                    ),
                                    @ExampleObject(
                                            name = "X-Device-ID",
                                            summary = "Некорректный заголовок X-Device-ID",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Заголовок 'X-Device-ID' пропущен или пуст" }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "User-Agent",
                                            summary = "Некорректный заголовок User-Agent",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Заголовок 'User-Agent' пропущен или пуст" }
                                                    """
                                    )
                            }
                    )
            ),
    })
    ResponseEntity<AuthResponseDto> login(
            Map<String, String> headers,
            LoginRequestDto loginRequestDto
    );

    @Operation(
            summary = "EP 2.2 Выход из аккаунта сотрудника банка",
            description = "Метод позволяет авторизированному пользователю завершить работу с в банковской системой"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK)
    })
    ResponseEntity<LogoutResponseDto> logout(@Parameter(hidden = true) AuthenticationFacade authentication);

    @Operation(
            summary = "EP 2.3 Изменение роли",
            description = """
                    Метод для изменения роли пользователя в системе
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
                                    name = "EntityNotFound",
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
    ResponseEntity<SuccessResponseDto> changeRole(@RequestBody RoleChangeRequestDto requestDto,
                                                  @Parameter(hidden = true) AuthenticationFacade principal);

}

