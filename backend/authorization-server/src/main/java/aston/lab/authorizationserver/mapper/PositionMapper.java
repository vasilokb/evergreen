package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.dto.response.PositionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PositionMapper {

    @Mapping(target = "positionId", source = "id")
    @Mapping(target = "positionName", source = "name")
    @Mapping(target = "positionDelete", source = "deleted")
    PositionDto toDto(Position position);

    List<PositionDto> toPositionDtoList(List<Position> positions);

}
