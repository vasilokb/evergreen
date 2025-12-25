package aston.lab.clientserver.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ClientItem {

    private  final String clientName;
    private final String inn;
    private final String ogrn;
    private final Boolean isActive;

}