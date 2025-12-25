package aston.lab.employeeserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Информация о кредитных сделках (виджет)")
public class LoanDealsWidgetDto {

    @Schema(description = "Идентификатор кредитного договора", example = "EVG-0202-0002-005")
    private String creditNumber;

    @Schema(description = "Сокращенное имя клиента", example = "АО \"Ромашка\"")
    private String nameClient;

    @Schema(description = "Запрашиваемая сумма по траншу", example = "1000000.00")
    private Double takenAmount;

    @Schema(description = "Дата создания сделки", example = "30-12-2024")
    private String createdDate;

    @Schema(description = """
            Статус договора.
            Возможные значения:
            • UNDER APPROVAL – На согласовании
            • FORMATION – На формировании
            • REJECTED_BY_CLIENT – Отказ по инициативе клиента
            • ISSUED – Выдан
            • CLOSED – Закрыт""")
    private String status;

}
