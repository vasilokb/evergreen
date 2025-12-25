package aston.lab.clientserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ClientManagerController {

    @Operation(
            summary = "Ep 3.1.5 Получение всех записей для manager_id",
            description = """
                    Данный метод позволяет получить менеджера с минимальным количеством клиентов и\
                    список всех клиентских менеджеров с количеством активных клиентов
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"),
            @ApiResponse(responseCode = "400")
    })
    @GetMapping("assignManager")
    ResponseEntity<Map<UUID, Long>> getManagersId(@RequestParam List<UUID> idList);

}
