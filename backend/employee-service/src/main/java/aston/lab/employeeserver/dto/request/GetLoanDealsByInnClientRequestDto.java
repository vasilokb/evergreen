package aston.lab.employeeserver.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Запрос на получение сделок по ИНН клиента")
public class GetLoanDealsByInnClientRequestDto {

    @Schema(description = "ИНН клиента", example = "7707083893")
    private String innClient;

}
