package aston.lab.clientserver.mapper;
import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class BusinessVolumeMapperTest {

    private final BusinessVolumeMapper mapper = Mappers.getMapper(BusinessVolumeMapper.class);

    @Test
    void shouldMapListToDtoList() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        BusinessVolume bv1 = BusinessVolume.builder()
                .id(id1)
                .category("Малый бизнес")
                .build();

        BusinessVolume bv2 = BusinessVolume.builder()
                .id(id2)
                .category("Крупный бизнес")
                .build();

        List<BusinessVolumeResponseDto> result = mapper.toListDto(List.of(bv1, bv2));

        assertThat(result).hasSize(2);

        BusinessVolumeResponseDto dto1 = result.get(0);
        BusinessVolumeResponseDto dto2 = result.get(1);

        assertThat(dto1.id()).isEqualTo(id1);
        assertThat(dto1.category()).isEqualTo("Малый бизнес");

        assertThat(dto2.id()).isEqualTo(id2);
        assertThat(dto2.category()).isEqualTo("Крупный бизнес");
    }

    @Test
    void shouldReturnEmptyListForEmptyInput() {
        List<BusinessVolumeResponseDto> result = mapper.toListDto(List.of());
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnNullForNullInput() {
        List<BusinessVolumeResponseDto> result = mapper.toListDto(null);
        assertThat(result).isNull();
    }

}
