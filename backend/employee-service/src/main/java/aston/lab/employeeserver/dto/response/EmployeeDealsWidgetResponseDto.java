package aston.lab.employeeserver.dto.response;

import aston.lab.employeeserver.dto.LoanDealsWidgetDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "EmployeeDealsWidgetResponseDto", description = "DTO для виджета сделок сотрудника")
public class EmployeeDealsWidgetResponseDto {

    @Schema(description = "Количество сделок на утверждении", example = "556")
    private long underApprovalCount;

    @Schema(description = "Количество сделок с ошибкой", example = "2")
    private long errorCount;

    @Schema(description = "Список сделок")
    private List<LoanDealsWidgetDto> deals;

}
