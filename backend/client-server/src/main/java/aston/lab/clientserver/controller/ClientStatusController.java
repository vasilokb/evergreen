package aston.lab.clientserver.controller;

import aston.lab.clientserver.dto.request.ActivationStatusRequest;
import aston.lab.clientserver.dto.response.ActivationStatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

public interface ClientStatusController {

    @Operation(
            summary = "EP 3.3 Активация/деактивация статуса активности клиента",
            description = "Данный метод позволяет авторизованному пользователю с ролью \"Администратор\" " +
                    "деактивировать/активировать учетные записи клиентов"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статус клиентов успешно обновлен"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<ActivationStatusResponse> updateActivationStatus(
            @Valid @RequestBody ActivationStatusRequest request);

}
