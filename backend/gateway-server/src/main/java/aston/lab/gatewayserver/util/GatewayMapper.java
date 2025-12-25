package aston.lab.gatewayserver.util;

import aston.lab.gatewayserver.dto.request.bki.BkiRequestDto;
import aston.lab.gatewayserver.dto.request.scoring.ScoringRequestDto;
import aston.lab.gatewayserver.dto.response.bki.BkiResponseDto;
import aston.lab.gatewayserver.dto.response.scoring.ScoringResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GatewayMapper {

    @Mapping(source = "fullNameClient", target = "organizationName")
    @Mapping(source = "addressLegal", target = "legalAddress")
    @Mapping(source = "ogrn", target = "OGRN")
    @Mapping(source = "inn", target = "INN")
    @Mapping(source = "fullName", target = "Director")
    @Mapping(source = "number", target = "contactPhone")
    BkiRequestDto scoringRequestToBkiRequest(ScoringRequestDto request);

    ScoringResponseDto bkiResponseToScoringResponse(BkiResponseDto response);

}
