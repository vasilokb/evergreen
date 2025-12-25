package aston.lab.employeeserver.dto.request;

import aston.lab.employeeserver.config.StrictBooleanDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO для удаления сотрудника с указанием статуса и даты окончания")
public class EmployeeDeletionRequestDto {

    @NotNull
    @JsonDeserialize(using = StrictBooleanDeserializer.class)
    @Schema(description = "Флаг удаления сотрудника", example = "true")
    private Boolean deleted;

    @Schema(description = "Дата окончания работы сотрудника", example = "31-12-2025")
    private LocalDate endDate;

    public boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

}
