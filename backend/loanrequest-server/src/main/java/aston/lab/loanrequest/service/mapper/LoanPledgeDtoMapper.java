package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanPledge;
import aston.lab.loanrequest.dto.PledgeDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoanPledgeDtoMapper {

    PledgeDto toDto(LoanPledge loanPledge);
}
