package aston.lab.currentaccount.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ClosureReasonDto {

    private Integer id;

    @Schema(
            description = "Короткое наименование причин закрытия счета.",
            example = "no_transactions"
    )
    private String name;

    @Schema(description = "Полное наименование причин закрытия счета.",
            example = "Отсутствие движений по счету"
    )
    private String description;

}
