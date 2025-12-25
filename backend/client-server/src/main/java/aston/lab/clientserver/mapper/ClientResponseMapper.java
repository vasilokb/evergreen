package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.TelNumber;
import aston.lab.clientserver.dto.response.ClientFindByIdDto;
import aston.lab.clientserver.dto.response.ClientFindByInnAndOgrnResponseDto;
import aston.lab.clientserver.dto.response.ClientItem;
import aston.lab.clientserver.dto.response.ClientPageResponseDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClientResponseMapper {

    @Mapping(target = "formOwnershipId", source = "formOwnershipId.id")
    @Mapping(target = "okvedId", source = "okvedId.id")
    @Mapping(target = "businessVolId", source = "businessVolId.id")
    @Mapping(target = "clientRepresentativeId", source = "clientRepresentativeId.id")
    @Mapping(target = "categoryId", expression = "java(client.getCategory() != null ? client.getCategory().getId() : null)")
    @Mapping(target = "telNumber", source = "telNumbers")
    @Mapping(target = "clientId", source = "id")
    ClientResponseDto clientToClientResponseDto(Client client);

    @Mapping(target = "formOwnershipId", source = "client.formOwnershipId.id")
    @Mapping(target = "okvedId", source = "client.okvedId.id")
    @Mapping(target = "businessVolId", source = "client.businessVolId.id")
    @Mapping(target = "clientRepresentativeId", source = "client.clientRepresentativeId.id")
    @Mapping(target = "telNumber", source = "telNumbers")
    ClientFindByInnAndOgrnResponseDto clientFindByInnAndOgrnResponseDto(Client client);

    @Mapping(target = "clientId", source = "id")
    @Mapping(target = "inn", source = "inn")
    @Mapping(target = "ogrn", source = "ogrn")
    @Mapping(target = "nameClient", source = "nameClient")
    @Mapping(target = "isActive", source = "isActive")
    ClientPageResponseDto clientToClientPageResponseDto(Client client);

    @Mapping(target = "formOwnership", source = "client.formOwnershipId.id")
    @Mapping(target = "okved", source = "client.okvedId.id")
    @Mapping(target = "businessVol", source = "client.businessVolId.id")
    @Mapping(target = "clientRepresentative", source = "client.clientRepresentativeId.id")
    @Mapping(target = "telNumber", source = "telNumbers")
    ClientFindByIdDto clientFindByIdDto(Client client);

    @Mapping(target = "clientName", source = "fullNameClient")
    @Mapping(target = "inn", source = "inn")
    @Mapping(target = "ogrn", source = "ogrn")
    @Mapping(target = "isActive", source = "isActive")
    ClientItem toClientItem(Client client);

    default ClientSearchResponseDto toClientSearchResponseDto(List<Client> clients) {
        List<ClientItem> clientItems = clients.stream()
                .map(this::toClientItem)
                .collect(Collectors.toList());
        return ClientSearchResponseDto.builder()
                .clients(clientItems)
                .build();
    }

    // Кастомный метод преобразования
    default List<String> mapTelNumbers(List<TelNumber> numbers) {
        return numbers.stream()
                .map(TelNumber::getNumber)
                .collect(Collectors.toList());
    }

}
