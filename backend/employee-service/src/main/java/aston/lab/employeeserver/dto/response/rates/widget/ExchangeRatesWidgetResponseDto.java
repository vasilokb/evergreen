package aston.lab.employeeserver.dto.response.rates.widget;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExchangeRatesWidgetResponseDto {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private String cursdate; // Дата актуальности курсов, например, "2025-08-13T00:00:00Z"

    @NotEmpty
    private String basecurrency = "RUB"; // Всегда "RUB"

    @NotNull
    @NotEmpty
    private List<CurrencyRateDto> rates; // Массив объектов с курсами валют

    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private String timestamp; // Время обновления, например, "2025-08-13T15:30:00Z"

}