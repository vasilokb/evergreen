package aston.lab.currentaccount.service.mapper;

import aston.lab.currentaccount.data.model.ClosureReason;
import aston.lab.currentaccount.dto.ClosureReasonDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClosureReasonMapper {
    ClosureReasonDto toClosureReasonDto(ClosureReason closureReason);
}
