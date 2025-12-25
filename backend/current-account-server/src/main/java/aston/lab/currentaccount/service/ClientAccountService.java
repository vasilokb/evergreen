package aston.lab.currentaccount.service;

import aston.lab.currentaccount.dto.BankAccountsInfoByInnRequestDto;
import aston.lab.currentaccount.dto.BankAccountsInfoResponseDto;

public interface ClientAccountService {
    BankAccountsInfoResponseDto getBankAccountInfoByInn(BankAccountsInfoByInnRequestDto requestDto);

}
