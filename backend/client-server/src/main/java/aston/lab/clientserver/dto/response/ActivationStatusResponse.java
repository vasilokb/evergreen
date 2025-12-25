package aston.lab.clientserver.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ActivationStatusResponse {

    @JsonProperty("updatedClients")
    private List<ClientStatus> updatedClients;

    @Data
    @AllArgsConstructor
    @Builder
    public static class ClientStatus {

        @JsonProperty("clientId")
        @Schema(description = "ИД клиента", example = "123e4567-e89b-12d3-a456-426614174000")
        private UUID clientId;

        @JsonProperty("isActive")
        @Schema(description = "Статус активности клиента", example = "true")
        private boolean isActive;

    }

}
