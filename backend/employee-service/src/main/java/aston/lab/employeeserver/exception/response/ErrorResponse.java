package aston.lab.employeeserver.exception.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "ErrorResponse", description = "Тело ответа с ошибкой")
public class ErrorResponse {

    private String status;

    private String message;

    public ErrorResponse(HttpStatus status, String message) {
        this.status = "%d".formatted(status.value());
        this.message = message;
    }
}
