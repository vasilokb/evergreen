package aston.lab.clientserver.dto.response;

import aston.lab.clientserver.data.model.Meta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientPagedResponseDto {

    private List<ClientPageResponseDto> totalItems;
    private Meta meta;

}