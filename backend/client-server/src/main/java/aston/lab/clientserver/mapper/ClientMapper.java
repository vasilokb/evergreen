package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.model.Meta;
import aston.lab.clientserver.dto.response.ClientPageResponseDto;
import aston.lab.clientserver.dto.response.ClientRepresentativeDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.springframework.data.domain.Page;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClientMapper {

    ClientRepresentativeDto clientRepresentativeToDto(ClientRepresentative clientRepresentative);

    @Mapping(source = "id", target = "clientId")
    ClientPageResponseDto clientToClientPageResponseDto(Client client);

    @Mapping(target = "totalItems", source = "content")
    @Mapping(target = "meta", expression = "java(createMeta(page))")
    ClientPagedResponseDto pageClientToClientPagedResponseDto(Page<Client> page);

    default Meta createMeta(Page<Client> page) {
        return Meta.builder()
                .page(page.getNumber() + 1)
                .totalPages(page.getTotalPages())
                .sortClientName("ASC")
                .build();
    }
}
