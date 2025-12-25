package ru.astondevs.evergreen.scoring_server.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import ru.astondevs.evergreen.scoring_server.dto.request.ProfitabilityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.request.TurnoverRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;

@Tag(name = "FinancialReportController")
public interface FinancialReportController {

    @Operation(
            summary = "EP 13.13 Расчет рентабельности активов",
            description = """
                    Данный метод позволяет посчитать рентабельность активов
                    и сохранить полученные расчеты в базу данных
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Рентабельность активов успешно рассчитана и сохранена в" +
                    " базе данных."),
            @ApiResponse(responseCode = "400", description = "Данные введены некорректно, повторите ввод"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<ProfitabilityResponseDto> calculateProfitability(@RequestBody @Valid ProfitabilityRequestDto profitabilityRequestDTO);

    @Operation(
            summary = "EP 13.14 Расчет оборачиваемости активов",
            description = """
                    Данный метод позволяет посчитать коэффициент оборачиваемости
                    активов и сохранить полученные расчеты в базу данных
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "коэффициент оборачиваемости активов успешно рассчитан и сохранен в базе данных."),
            @ApiResponse(responseCode = "400", description = "Данные введены некорректно, повторите ввод"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    ResponseEntity<TurnoverResponseDto> calculateTurnover(@RequestBody @Valid TurnoverRequestDto turnoverRequestDto);

}
