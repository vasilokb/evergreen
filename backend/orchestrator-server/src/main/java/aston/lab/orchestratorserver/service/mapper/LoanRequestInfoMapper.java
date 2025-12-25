package aston.lab.orchestratorserver.service.mapper;

import aston.lab.orchestratorserver.dto.GetRequestsResponseDto;
import aston.lab.orchestratorserver.dto.LoanRequestInfoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanRequestInfoMapper {

    @Mapping(source = "data", target = "loanRequestData")
    GetRequestsResponseDto toGetRequestsResponseDto(LoanRequestInfoResponseDto source);
}
