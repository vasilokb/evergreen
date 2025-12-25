package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Список должностей")
public record PositionsResponseDto(
        @Schema(description = "Список должностей") List<PositionDto> positions) {

}
