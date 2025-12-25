package aston.lab.employeeserver.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO для валидации токена доступа")
public record TokenValidationRequestDto(
        @Schema(description = "Токен доступа",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...") String accessToken) {

}
