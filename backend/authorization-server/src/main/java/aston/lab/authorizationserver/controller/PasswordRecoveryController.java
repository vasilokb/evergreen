package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.ResetPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.SetNewPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateCodeRequestDto;
import aston.lab.authorizationserver.dto.response.SetNewPasswordResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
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

@Tag(name = "PasswordRecoveryController")
public interface PasswordRecoveryController {

    @Operation(
            summary = "EP 2.2.10 Восстановление пароля",
            description = "Метод инициирует отправку письма на email с 6-ти значным кодом для смены пароля"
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
                                      "message": "Аккаунт с таким email не найден"
                                    }
                                    """)
                    )
            ),
    })
    ResponseEntity<Void> resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);

    @Operation(
            summary = "EP 2.2.10 Восстановление пароля",
            description = "Метод позволяет определить, является ли resetCode корректным"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "InvalidResetCode",
                                    summary = "Некорректный код",
                                    value = """
                                            {
                                                "status": 400,
                                                "message": "Некорректный код"
                                            }
                                            """
                            )
                    )
            ),
    })
    ResponseEntity<Void> validateCode(ValidateCodeRequestDto validateCodeRequestDto);

    @Operation(
            summary = "EP 2.2.10 Восстановление пароля",
            description = "Метод позволяет установить новый пароль, используя resetCode"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "InvalidResetCode",
                                    summary = "Некорректный код",
                                    value = """
                                            {
                                                "status": 400,
                                                "message": "Некорректный код"
                                            }
                                            """
                            )
                    )
            ),
    })
    ResponseEntity<SetNewPasswordResponseDto> setNewPassword(SetNewPasswordRequestDto setNewPasswordRequestDto);

}
