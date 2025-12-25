package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordResponseDto;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "ProfileController")
public interface ProfileController {

    @Operation(
            summary = "EP 2.5 Смена пароля от аккаунта сотрудника",
            description = "Данный метод позволяет авторизованному пользователю сменить пароля от аккаунта сотрудника"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
    })
    ResponseEntity<ChangeEmployeePasswordResponseDto> changePassword(
            @Parameter(hidden = true) AuthenticationFacade authentication,
            ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto
    );

}