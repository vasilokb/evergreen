package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Должность")
public record PositionDto(
        @Schema(description = "ID должности", example = "1") String positionId,
        @Schema(description = "Название должности", example = "Менеджер") String positionName,
        @Schema(description = "Флаг удаления", example = "false") Boolean positionDelete) {

}
