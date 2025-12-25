package aston.lab.employeeserver.dto.request;

import aston.lab.employeeserver.annotation.ValidPhotoFile;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@Schema(description = "Запрос на загрузку фото сотрудника")
public class EmployeePhotoRequestDto {

    @NotNull
    @ValidPhotoFile
    @Schema(description = "Файл фотографии")
    private MultipartFile file;

}
