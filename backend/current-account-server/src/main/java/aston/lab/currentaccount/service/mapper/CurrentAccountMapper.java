package aston.lab.currentaccount.service.mapper;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;

import aston.lab.currentaccount.dto.CurrentAccountInfoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CurrentAccountMapper {

    @Mapping(source = "client.nameClient", target = "nameClient")
    @Mapping(source = "client.innClient", target = "innClient")
    @Mapping(source = "client.ogrnClient", target = "ogrnClient")
    @Mapping(source = "account.serviceFeePercent", target = "serviceFee")
    @Mapping(source = "account.currency.codeCurrency", target = "codeCurrency")
    CurrentAccountInfoResponseDto toCurrentAccountInfoResponse(
            BankAccount account,
            ClientInfoDto client
    );
}
