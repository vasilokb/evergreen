package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.LoanRequestMessageInfoResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoanRequestMessageInfoDtoMapper {

    LoanRequestMessageInfoResponseDto toDto(LoanRequest entity);
}
