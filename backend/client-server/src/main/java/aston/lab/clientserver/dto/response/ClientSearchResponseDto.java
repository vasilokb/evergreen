package aston.lab.clientserver.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ClientSearchResponseDto {

    private List<ClientItem> clients;

}