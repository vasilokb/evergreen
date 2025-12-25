package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
@Schema(name = "EmployeePageResponseDto", description = "DTO для страницы сотрудников")
public class EmployeePageResponseDto {

    @Schema(description = "Общее количество страниц", example = "10")
    private int totalPages;

    @Schema(description = "Текущая страница", example = "1")
    private int currentPage;

    @Schema(description = "Список сотрудников")
    private List<EmployeeResponseDto> data;

}
