package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.data.model.Category;
import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.model.FormOwnership;
import aston.lab.clientserver.data.model.Okved;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClientRequestMapper {

    @Mapping(target = "formOwnershipId", expression = "java(mapFormOwnershipId(dto.getFormOwnershipId()))")
    @Mapping(target = "okvedId", expression = "java(mapOkved(dto.getOkvedId()))")
    @Mapping(target = "businessVolId", expression = "java(mapBusinessVolId(dto.getBusinessVolId()))")
    @Mapping(target = "clientRepresentativeId", expression = "java(mapClientRepresentative(dto.getClientRepresentativeId()))")
    @Mapping(target = "category", expression = "java(mapCategory(dto.getCategoryId()))")
    Client toEntity(ClientRequestDto dto);

    @Mapping(target = "telNumbers", ignore = true)
    Client clientRequestDtoToClient(ClientRequestDto clientRequestDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "telNumbers", ignore = true)
    @Mapping(target = "formOwnershipId", ignore = true)
    @Mapping(target = "okvedId", ignore = true)
    @Mapping(target = "businessVolId", ignore = true)
    @Mapping(target = "clientRepresentativeId", ignore = true)
    void updateClientFromDto(ClientRequestDto clientRequestDto, @MappingTarget Client client);

    // Кастомные методы преобразования
    default FormOwnership mapFormOwnershipId(String id) {
        if (id == null) return null;
        return FormOwnership.builder().id(UUID.fromString(id)).build();
    }

    default Okved mapOkved(String id) {
        if (id == null) return null;
        return Okved.builder().id(UUID.fromString(id)).build();
    }

    default BusinessVolume mapBusinessVolId(String id) {
        if (id == null) return null;
        return BusinessVolume.builder().id(UUID.fromString(id)).build();
    }

    default ClientRepresentative mapClientRepresentative(String id) {
        if (id == null) return null;
        return ClientRepresentative.builder().id(UUID.fromString(id)).build();
    }

    default Category mapCategory(String id) {
        if (id == null) return null;
        return Category.builder().id(UUID.fromString(id)).build();
    }

}
