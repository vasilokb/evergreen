package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.ValidPhotoFile;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
public class EmployeePhotoRequestDto {

    @NotNull
    @ValidPhotoFile
    private MultipartFile file;

}