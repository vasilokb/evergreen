package ru.astondevs.evergreen.scoring_server.exception.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
@Builder
@AllArgsConstructor
public class ErrorResponse {

    private HttpStatus status;

    private String message;

    public int getStatus() {
        return status.value();
    }

}
