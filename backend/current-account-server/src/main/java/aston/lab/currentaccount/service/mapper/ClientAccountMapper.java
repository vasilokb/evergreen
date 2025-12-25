package aston.lab.currentaccount.service.mapper;

import aston.lab.currentaccount.data.projection.ActiveClientAccountInfoProjection;
import aston.lab.currentaccount.data.projection.ClientAccountInfoProjection;
import aston.lab.currentaccount.dto.ClientAccountInfo;
import aston.lab.currentaccount.dto.ClientAccountInfoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientAccountMapper {

    @Mapping(source = "clientId", target = "clientId")
    @Mapping(source = "bic", target = "bic")
    @Mapping(source = "swiftCode", target = "swiftCode")
    ClientAccountInfoResponseDto toClientAccountInfo(ClientAccountInfoProjection clientAccountInfoProjection);

    @Mapping(source = "currAccId", target = "currAccId")
    @Mapping(source = "accountNumber", target = "accountNumber")
    @Mapping(source = "typeAccount", target = "typeAccount")
    @Mapping(source = "balance", target = "balance")
    @Mapping(source = "openDate", target = "openDate")
    ClientAccountInfo toActiveClientAccountInfo(ActiveClientAccountInfoProjection clientAccountInfoProjection);

}
