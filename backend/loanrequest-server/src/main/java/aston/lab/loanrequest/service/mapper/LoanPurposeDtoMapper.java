package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanPurpose;
import aston.lab.loanrequest.dto.PurposeDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoanPurposeDtoMapper {

    PurposeDto toDto(LoanPurpose loanPurpose);
}
