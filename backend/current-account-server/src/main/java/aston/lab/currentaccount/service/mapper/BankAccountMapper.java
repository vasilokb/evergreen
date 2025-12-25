package aston.lab.currentaccount.service.mapper;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.dto.BankAccountInfo;
import aston.lab.currentaccount.dto.CurrentAccountInfoResponseDto;
import aston.lab.currentaccount.dto.LockOrUnlockAccountResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BankAccountMapper {

    @Mapping(target = "nameClient", source = "clientAccount.nameClient")
    BankAccountInfo toBankAccountInfo(BankAccount bankAccount);

    @Mapping(target = "nameClient", source = "clientAccount.nameClient")
    @Mapping(target = "innClient", source = "clientAccount.innClient")
    @Mapping(target = "ogrnClient", source = "clientAccount.ogrnClient")
    @Mapping(target = "codeCurrency", source = "currency.codeCurrency")
    CurrentAccountInfoResponseDto toCurrentAccountInfoResponseDto(BankAccount bankAccount);

    LockOrUnlockAccountResponseDto bankAccountToLockOrUnlockAccountResponseDto(BankAccount bankAccount);
}
