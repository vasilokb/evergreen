package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.integration.client.dto.response.ClientFindByIdDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LoanRequestToClientDtoMapper {

    @Mapping(source = "nameClient", target = "fullNameClient")
    @Mapping(source = "innClient", target = "inn")
    @Mapping(source = "ogrnClient", target = "ogrn")
    @Mapping(source = "formOwnership", target = "formOwnership")
    @Mapping(source = "okvedClient", target = "okved")
    ClientFindByIdDto toClientFindByIdDto(LoanRequest loanRequest);
}
