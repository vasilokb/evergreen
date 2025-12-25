package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateTokenRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.TokenValidationResponse;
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

@Tag(name = "TokenController")
public interface TokenController {

    @Operation(
            summary = "Метод проверки access token-а",
            description = "Метод позволяет определить, является ли текущий accessToken актуальным"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = ResponseCode.OK,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TokenValidationResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.UNAUTHORIZED,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                        "status": 401,
                                        "message": "Срок действия токена истек"
                                    }""")
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.FORBIDDEN,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                        "status": 403,
                                        "message": "Токен отозван"
                                    }
                                    """)
                    )
            ),
    })
    ResponseEntity<TokenValidationResponse> validateToken(ValidateTokenRequestDto validateTokenRequestDto);

    @Operation(
            summary = "Метод обновления access token-а",
            description = "Метод позволяет получить данные для аутентификации по refreshToken-у"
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
                    responseCode = ResponseCode.UNAUTHORIZED,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                        "status": 401,
                                        "message": "Срок действия токена истек"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.FORBIDDEN,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject("""
                                    {
                                        "status": 403,
                                        "message": "Токен отозван"
                                    }
                                    """)
                    )
            ),
    })
    ResponseEntity<AuthResponseDto> refreshToken(RefreshTokenRequestDto refreshTokenDto);

}
