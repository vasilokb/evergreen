package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.response.RoleResponseDto;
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

import java.util.List;

@Tag(name = "RoleController", description = "Контроллер для взаимодействия с ролями")
public interface RoleController {

    @Operation(summary = """
            EP 2.0 Получение списка ролей для отображения в выпадающем списке для пользователя с ролью администратор""",
            description = """
                    Данный метод позволяет авторизованному  пользователю с ролью Администратора
                     получать список существующих в системе ролей.""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.UNAUTHORIZED,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "status": 401,
                                                "message": "Ошибка авторизации"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<List<RoleResponseDto>> getAllRole();

}
