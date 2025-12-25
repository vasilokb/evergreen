package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.dto.ClientLimitResponseDto;
import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitAutofillResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubLoanAutofillDtoMapper {

    @Mapping(source = "client.clientName", target = "clientName")
    @Mapping(source = "client.inn", target = "inn")
    @Mapping(source = "client.ogrn", target = "ogrn")
    @Mapping(source = "client.formOwnership", target = "formOwnership")
    @Mapping(source = "client.okved", target = "okved")
    @Mapping(source = "limit.approvedAmount", target = "approvedAmount")
    @Mapping(source = "limit.remainingAmount", target = "remainingAmount")
    @Mapping(source = "limit.approvedRate", target = "approvedRate")
    ClientLimitResponseDto toDto(ClientResponseDto client, LimitAutofillResponseDto limit);
}
