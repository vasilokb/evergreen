package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.dto.response.PositionDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PositionMapperTest {

    private final PositionMapper positionMapper = Mappers.getMapper(PositionMapper.class);

    private final Position position = new Position(UUID.randomUUID(), "Position1", false, null);

    @Test
    void toDtoTest() {
        var expected = new PositionDto(position.getId().toString(), position.getName(), position.isDeleted());

        var actual = positionMapper.toDto(position);

        assertEquals(expected, actual);
    }

    @Test
    void toPositionDtoListTest() {
        var expected = List.of(new PositionDto(position.getId().toString(), position.getName(), position.isDeleted()));

        List<PositionDto> actual = positionMapper.toPositionDtoList(List.of(position));

        assertEquals(expected, actual);
    }

}
