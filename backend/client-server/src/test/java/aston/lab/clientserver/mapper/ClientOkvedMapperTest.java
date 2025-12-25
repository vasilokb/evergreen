package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.ClientOkveds;
import aston.lab.clientserver.dto.response.ClientOkvedDTO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

public class ClientOkvedMapperTest {

    private final ClientOkvedMapper mapper = Mappers.getMapper(ClientOkvedMapper.class);

    @Test
    void shouldMapListToDtoList() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        ClientOkveds co1 = new ClientOkveds();
        co1.setId(id1);
        co1.setCode("code1");
        co1.setName("name1");

        ClientOkveds co2 = new ClientOkveds();
        co2.setId(id2);
        co2.setCode("code2");
        co2.setName("name2");

        List<ClientOkvedDTO> result = mapper.toListDto(List.of(co1, co2));

        assertThat(result).hasSize(2);

        ClientOkvedDTO dto1 = result.get(0);
        ClientOkvedDTO dto2 = result.get(1);

        assertThat(dto1.id()).isEqualTo(id1);
        assertThat(dto1.code()).isEqualTo("code1");
        assertThat(dto1.name()).isEqualTo("name1");

        assertThat(dto2.id()).isEqualTo(id2);
        assertThat(dto2.code()).isEqualTo("code2");
        assertThat(dto2.name()).isEqualTo("name2");
    }

    @Test
    void shouldReturnEmptyListForEmptyInput() {
        List<ClientOkvedDTO> result = mapper.toListDto(List.of());
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnNullForNullInput() {
        List<ClientOkvedDTO> result = mapper.toListDto(null);
        assertThat(result).isNull();
    }

}
