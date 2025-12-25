package aston.lab.employeeserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Фото сотрудника")
public class EmployeePhotoResponseDto {

    @Schema(description = "MIME-тип контента", example = "image/jpeg")
    private String contentType;

    @Schema(description = "Размер файла (байт)", example = "204800")
    private int contentLength;

    @Schema(description = "Содержимое фото в байтах")
    private byte[] answerBody;

}
