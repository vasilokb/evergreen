package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.data.repository.ClientAccountRepository;
import aston.lab.currentaccount.dto.BankAccountsInfoByInnRequestDto;
import aston.lab.currentaccount.dto.BankAccountsInfoResponseDto;
import aston.lab.currentaccount.service.ClientAccountService;
import aston.lab.currentaccount.service.mapper.BankAccountMapper;
import aston.lab.currentaccount.service.validator.ValidationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class ClientAccountServiceImpl implements ClientAccountService {

    private final ClientAccountRepository clientAccountRepository;
    private final BankAccountMapper bankAccountMapper;
    private final ValidationService validator;

    @Override
    public BankAccountsInfoResponseDto getBankAccountInfoByInn(BankAccountsInfoByInnRequestDto requestDto) {
        validator.requireNotNullIllegalArgument(requestDto, "request cannot be null");
        validator.requireNotNullIllegalArgument(requestDto.getInnClient(), "InnClient cannot be null");

        ClientAccount clientAccount = clientAccountRepository.findWithBankAccountsByInnClient(requestDto.getInnClient())
                .orElseThrow(() -> new EntityNotFoundException("Клиент с таким ИНН не найден"));
        List<BankAccount> bankAccounts = clientAccount.getBankAccounts();
        return new BankAccountsInfoResponseDto(
                bankAccounts.stream()
                        .map(bankAccountMapper::toBankAccountInfo)
                        .toList()
        );
    }

}
