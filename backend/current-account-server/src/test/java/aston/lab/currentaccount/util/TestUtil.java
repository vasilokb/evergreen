package aston.lab.currentaccount.util;

import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.constant.TypeAccount;
import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.BankDetails;
import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.data.model.Currency;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateResponseDto;
import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import aston.lab.currentaccount.dto.CreateBankAccountRequestDto;
import aston.lab.currentaccount.dto.CreateBankAccountResponseDto;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import aston.lab.currentaccount.dto.LockOrUnlockAccountRequestDto;
import aston.lab.currentaccount.dto.LockOrUnlockAccountResponseDto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class TestUtil {
    public static final String BASE_URL_PLACEHOLDER = "service.base-url";
    public static final String BASE_URL = "/api/v1.0/currentaccount-service";
    public static final String INVALID_REQUEST = "Некорректный запрос. Проверьте параметры.";
    public static final String VALIDATION_ERROR = "Ошибка валидации";
    //public static final String RESOURCE_NOT_FOUND = "Сервер не может найти данные согласно запросу.";

    public static ClientAccount createClientAccount() {return ClientAccount.builder()
            .clientId(UUID.randomUUID())
            .build();}

    public static Currency createCurrency(){
        return Currency.builder()
                .codeCurrency("RUB")
                .title("Российский рубль")
                .build();
    }
    public static BankDetails createBankDetails(){
        return BankDetails.builder()
            .bankDetailsId(UUID.randomUUID())
            .bankName("ПАО EverGreen")
            .address("г. Москва, Пресненская наб., д. 6,стр. 2")
            .bic("000000000")
            .kpp("773601001")
            .inn("7702387167")
            .swiftCode("EVGRRUMS")
            .build();
    }

    public static ClientInfoDto createClientInfoDto() {
        return ClientInfoDto.builder()
                .nameClient("")
                .innClient("")
                .ogrnClient("")
                .build();
    }

    public static CreateBankAccountRequestDto createBankAccountRequestDto(){
        return CreateBankAccountRequestDto.builder()
                .clientId(UUID.randomUUID())
                .legalStatus(0)
                .openPurpose(0)
                .accountCurrency(0)
                .unitCode(0)
                .typeAccount(TypeAccount.PAYMENT)
                .codeCurrency("RUB")
                .bankDetailsId(UUID.randomUUID())
                .status(Status.ACTIVE)
                .build();
    }
    public static BankAccount createbankAccount(){
        return BankAccount.builder()
                .currAccId(UUID.randomUUID())
                .clientAccount(createClientAccount())
                .currency(createCurrency())
                .bankDetails(createBankDetails())
                .accountNumber("00000000300000000000")
                .openDate(OffsetDateTime.now())
                .closeDate(null)
                .balance(BigDecimal.ZERO)
                .typeAccount(TypeAccount.PAYMENT)
                .status(Status.ACTIVE)
                .mainAccount(false)
                .serviceFeePercent(new BigDecimal("0.01"))
                .build();
    }
    public static CreateBankAccountResponseDto createBankAccountResponseDto(){
        return CreateBankAccountResponseDto.builder()
            .message("Счет 00000000300000000001 успешно создан")
            .build();
    }

    public static class EP_9_2 {
        public static class ParamsWithFilters implements ArgumentsProvider {
            @Override
            public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
                return Stream.of(
                        Arguments.of(BankAccountsInfoWithFilteringRequestDto.builder()
                                .accountNumber("40702810684556899955")
                                .build()),
                        Arguments.of(BankAccountsInfoWithFilteringRequestDto.builder()
                                .innClient("7701234567")
                                .build()),
                        Arguments.of(BankAccountsInfoWithFilteringRequestDto.builder()
                                .openingDateFrom(OffsetDateTime.parse("2015-12-31T21:00:00Z"))
                                .build()),
                        Arguments.of(BankAccountsInfoWithFilteringRequestDto.builder()
                                .nameClient("Космические Технологии")
                                .status(Status.ACTIVE)
                                .build()),
                        Arguments.of(BankAccountsInfoWithFilteringRequestDto.builder()
                                .nameClient("Космические Технологии")
                                .innClient("7701234567")
                                .build()),
                        Arguments.of(BankAccountsInfoWithFilteringRequestDto.builder()
                                .accountNumber("40702810684556899955")
                                .nameClient("Космические Технологии")
                                .innClient("7701234567")
                                .typeAccount(TypeAccount.PAYMENT)
                                .sortBy(BankAccountsInfoWithFilteringRequestDto.SortByEnum.INN_CLIENT)
                                .build())
                );
            }
        }

        public static BankAccountsInfoWithFilteringRequestDto paramsWithNoFilters() {
            return BankAccountsInfoWithFilteringRequestDto.builder()
                    .pageNumber(1)
                    .sortBy(EntityUtils.Pagination.DEFAULT_ACCOUNT_INFO_SORT_BY)
                    .sortDirection(EntityUtils.Pagination.DEFAULT_SORT_DIRECTION)
                    .build();
        }

        public static BankAccountsInfoWithFilteringRequestDto paramsWithNullDefaultParams() {
            return BankAccountsInfoWithFilteringRequestDto.builder()
                    .accountNumber(null)
                    .nameClient(null)
                    .innClient("7701234567")
                    .pageNumber(null)
                    .sortDirection(null)
                    .sortDirection(null)
                    .build();
        }

        public static BankAccountsInfoWithFilteringRequestDto paramsWithNoMatchingAccounts() {
            return BankAccountsInfoWithFilteringRequestDto.builder()
                    .innClient("1234567891")
                    .pageNumber(1)
                    .sortBy(EntityUtils.Pagination.DEFAULT_ACCOUNT_INFO_SORT_BY)
                    .sortDirection(EntityUtils.Pagination.DEFAULT_SORT_DIRECTION)
                    .build();
        }

        public static BankAccountsInfoWithFilteringRequestDto paramsWithMatchingAccounts() {
            return BankAccountsInfoWithFilteringRequestDto.builder()
                    .innClient("0987654321")
                    .pageNumber(1)
                    .sortBy(EntityUtils.Pagination.DEFAULT_ACCOUNT_INFO_SORT_BY)
                    .sortDirection(EntityUtils.Pagination.DEFAULT_SORT_DIRECTION)
                    .build();
        }

        public static Page<BankAccount> bankAccountsEmptyPage() {
            return new PageImpl<>(new ArrayList<>(),
                    PageRequest.of(paramsWithNoMatchingAccounts().getPageNumber() - 1, 20),
                    0
            );
        }

        public static Page<BankAccount> bankAccountsPage() {
            List<BankAccount> content = IntStream.range(0, 15)
                    .mapToObj( i -> new BankAccount())
                    .collect(Collectors.toList());
            return new PageImpl<>(content,
                    PageRequest.of(paramsWithMatchingAccounts().getPageNumber() - 1, 20),
                    55);
        }
    }

    public static LockOrUnlockAccountRequestDto createLockOrUnlockAccountRequestDto(
            LockOrUnlockAccountRequestDto.StatusEnum statusEnum,
            UUID id
    ) {
        return LockOrUnlockAccountRequestDto.builder()
                .currAccId(id)
                .status(statusEnum)
                .build();
    }

    public static LockOrUnlockAccountResponseDto createLockAccountResponseDto(){
        return LockOrUnlockAccountResponseDto.builder()
                .success(true)
                .currAccId(UUID.fromString("123e4567-e89b-12d3-a456-426655440006"))
                .status(Status.valueOf("BLOCKED"))
                .message("Счет успешно заблокирован")
                .build();
    }

    public static LockOrUnlockAccountResponseDto createUnlockAccountResponseDto(){
        return LockOrUnlockAccountResponseDto.builder()
                .success(true)
                .currAccId(UUID.fromString("123e4567-e89b-12d3-a456-426655440004"))
                .status(Status.valueOf("ACTIVE"))
                .message("Счет успешно разблокирован")
                .build();
    }

    public static ChangeRepaymentDateRequestDto buildRepaymentDateRequest(OffsetDateTime date) {
        return ChangeRepaymentDateRequestDto.builder()
                .currAccId(UUID.randomUUID())
                .commissionRepaymentDate(date)
                .build();
    }

    public static ChangeRepaymentDateResponseDto createChangeRepaymentDateResponseDto(OffsetDateTime date){
        return ChangeRepaymentDateResponseDto.builder()
                .message("Данные успешно изменены")
                .commissionRepaymentDate(date)
                .build();
    }
}
