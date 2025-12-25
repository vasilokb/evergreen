package aston.lab.employeeserver.mapper;


import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.dto.response.PositionDto;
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

