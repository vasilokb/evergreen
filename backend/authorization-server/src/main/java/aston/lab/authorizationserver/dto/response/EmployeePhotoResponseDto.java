package aston.lab.authorizationserver.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmployeePhotoResponseDto {

    private String contentType;

    private int contentLength;

    private byte[] answerBody;
    
}
