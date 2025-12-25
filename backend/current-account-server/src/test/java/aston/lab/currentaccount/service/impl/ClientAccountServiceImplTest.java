package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.data.repository.ClientAccountRepository;
import aston.lab.currentaccount.dto.BankAccountInfo;
import aston.lab.currentaccount.dto.BankAccountsInfoByInnRequestDto;
import aston.lab.currentaccount.service.mapper.BankAccountMapper;
import aston.lab.currentaccount.service.validator.ValidationService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для ClientAccountServiceImplTest")
class ClientAccountServiceImplTest {

    @Mock
    private ClientAccountRepository clientAccountRepository;
    @Spy
    private ValidationService validator;
    @Spy
    private BankAccountMapper mapper = Mappers.getMapper(BankAccountMapper.class);
    @InjectMocks
    private ClientAccountServiceImpl clientAccountService;

    @Nested
    class GetAccountInfoByInn {
        private final BankAccountsInfoByInnRequestDto requestDto = new BankAccountsInfoByInnRequestDto("1234567890");
        @Test
        @DisplayName(value = "Успешное получение данных по ИНН")
        public void getAccountInfoByInn_is_ok() {
            ClientAccount clientAccount = new ClientAccount();
            clientAccount.setBankAccounts(List.of(new BankAccount(), new BankAccount()));
            when(clientAccountRepository.findWithBankAccountsByInnClient(any()))
                    .thenReturn(Optional.of(clientAccount));
            when(mapper.toBankAccountInfo(any())).thenReturn(new BankAccountInfo());
            assertNotNull(clientAccountService.getBankAccountInfoByInn(requestDto));
            assertEquals(2, clientAccountService.getBankAccountInfoByInn(requestDto).getData().size());
        }

        @Test
        @DisplayName(value = "Попытка получить данные клиента, которого нет в БД")
        public void getAccountInfoByInn_when_client_not_found() {
            when(clientAccountRepository.findWithBankAccountsByInnClient(any()))
                    .thenReturn(Optional.empty());
            assertThrows(EntityNotFoundException.class,
                    () -> clientAccountService.getBankAccountInfoByInn(requestDto));
        }

        @Test
        @DisplayName("null во входных параметрах")
        public void getAccountInfoByInn_nullInput_shouldThrowIllegalArgumentException(){
            BankAccountsInfoByInnRequestDto requestDto = new BankAccountsInfoByInnRequestDto(null);

            assertThrows(IllegalArgumentException.class,
                    ()-> clientAccountService.getBankAccountInfoByInn(null));
            assertThrows(IllegalArgumentException.class,
                    ()-> clientAccountService.getBankAccountInfoByInn(requestDto));
        }
    }

}