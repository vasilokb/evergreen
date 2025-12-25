package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanStatus;
import aston.lab.loanrequest.dto.LoanStatusDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanStatusDtoMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    LoanStatusDto toDto(LoanStatus loanStatus);
}
