package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.integration.client.dto.response.ClientFindByIdDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientInfoDtoMapper {

    @Mapping(source = "fullNameClient", target = "clientName")
    @Mapping(source = "inn", target = "inn")
    @Mapping(source = "ogrn", target = "ogrn")
    @Mapping(source = "formOwnership", target = "formOwnership")
    @Mapping(source = "okved", target = "okved")
    ClientResponseDto toDto(ClientFindByIdDto clientFindByIdDto);
}
