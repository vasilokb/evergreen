package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.BankDetails;
import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.data.model.ClosureReason;
import aston.lab.currentaccount.data.model.Currency;
import aston.lab.currentaccount.data.projection.ActiveClientAccountInfoProjection;
import aston.lab.currentaccount.data.repository.BankAccountRepository;
import aston.lab.currentaccount.data.repository.BankDetailsRepository;
import aston.lab.currentaccount.data.repository.ClientAccountRepository;
import aston.lab.currentaccount.data.repository.CurrencyRepository;
import aston.lab.currentaccount.data.repository.TransactionAccountRepository;
import aston.lab.currentaccount.data.specification.BankAccountSpecification;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingDto;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingRequest;
import aston.lab.currentaccount.dto.ApproveOrRejectClosing;
import aston.lab.currentaccount.dto.BankAccountInfo;
import aston.lab.currentaccount.dto.BankAccountsInfoPageResponseDto;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateResponseDto;
import aston.lab.currentaccount.dto.CheckTransactionsExistResponseDto;
import aston.lab.currentaccount.dto.ClientAccountInfo;
import aston.lab.currentaccount.dto.ClientAccountInfoResponseDto;
import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import aston.lab.currentaccount.dto.ClientAccountResponseDto;
import aston.lab.currentaccount.dto.CloseBankAccountResponseDto;
import aston.lab.currentaccount.dto.CreateBankAccountRequestDto;
import aston.lab.currentaccount.dto.CreateBankAccountResponseDto;
import aston.lab.currentaccount.dto.CurrentAccountInfoResponseDto;
import aston.lab.currentaccount.dto.DeleteAccountClosureReasonResponseDto;
import aston.lab.currentaccount.dto.LockOrUnlockAccountRequestDto;
import aston.lab.currentaccount.dto.LockOrUnlockAccountResponseDto;
import aston.lab.currentaccount.dto.MainAccountAssignmentRequestDto;
import aston.lab.currentaccount.dto.MainAccountAssignmentResponseDto;
import aston.lab.currentaccount.dto.Pagination;
import aston.lab.currentaccount.dto.SendCloseApprovalResponseDto;
import aston.lab.currentaccount.dto.UpdateClosureReasonResponseDto;
import aston.lab.currentaccount.exception.AccountConflictException;
import aston.lab.currentaccount.exception.AccountNotAwaitingConfirmation;
import aston.lab.currentaccount.exception.BankAccountStatusException;
import aston.lab.currentaccount.exception.ClientStatusConflictException;
import aston.lab.currentaccount.exception.InvalidReferenceException;
import aston.lab.currentaccount.exception.NotFoundException;
import aston.lab.currentaccount.exception.UnexpectedStatusException;
import aston.lab.currentaccount.integration.kafka.producer.service.KafkaSenderServiceOutbox;
import aston.lab.currentaccount.service.BankAccountService;
import aston.lab.currentaccount.integration.client.service.ClientService;
import aston.lab.currentaccount.service.mapper.BankAccountMapper;
import aston.lab.currentaccount.service.mapper.ClientAccountMapper;
import aston.lab.currentaccount.service.mapper.CurrentAccountMapper;
import aston.lab.currentaccount.service.mapper.KafkaMessageMapper;
import aston.lab.currentaccount.service.validator.ValidationService;
import aston.lab.currentaccount.util.BankAccountUtils;
import aston.lab.currentaccount.util.EntityUtils;
import aston.lab.currentaccount.util.MessageUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static aston.lab.currentaccount.util.BankAccountUtils.createBankAccountNumber;
import static aston.lab.currentaccount.util.DateTimeFormatUtils.offsetDateTimeToString;

@Service
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final CurrencyRepository currencyRepository;
    private final ClientAccountRepository clientAccountRepository;
    private final BankDetailsRepository bankDetailsRepository;
    private final TransactionAccountRepository transactionAccountRepository;
    private final BankAccountMapper bankAccountMapper;
    private final ClientAccountMapper clientAccountMapper;
    private final ValidationService validator;
    private final KafkaSenderServiceOutbox kafkaSenderServiceOutbox;
    private final KafkaMessageMapper kafkaMessageMapper;
    private final MessageUtils messageUtils;
    private final ClientService clientService;
    private final CurrentAccountMapper  currentAccountMapper;

    @Override
    public BankAccountsInfoPageResponseDto getInfoWithFiltering(BankAccountsInfoWithFilteringRequestDto filters) {
        validator.requireNotNullIllegalArgument(filters, "filters cannot be null");
        validator.validateFilters(filters);
        Pageable pageable = PageRequest.of(filters.getPageNumber() - 1, EntityUtils.Pagination.DEFAULT_PAGE_SIZE);
        Page<BankAccount> bankAccountsPage = bankAccountRepository
                .findAll(BankAccountSpecification.filterByParams(filters), pageable);

        List<BankAccountInfo> bankAccountInfoList = bankAccountsPage.getContent().stream()
                                                                    .map(bankAccountMapper::toBankAccountInfo)
                                                                    .collect(Collectors.toList());

        Pagination pagination = Pagination.builder()
                                          .currentPage(bankAccountsPage.getNumber() + 1)
                                          .pageSize(bankAccountsPage.getSize())
                                          .totalPages(bankAccountsPage.getTotalPages())
                                          .totalItems(bankAccountsPage.getTotalElements())
                                          .itemsOnPage(bankAccountsPage.getNumberOfElements())
                                          .build();

        return BankAccountsInfoPageResponseDto.builder()
                                              .pagination(pagination)
                                              .data(bankAccountInfoList)
                                              .build();
    }

    @Override
    @Transactional
    public DeleteAccountClosureReasonResponseDto deleteAccountClosureReason(UUID curAccId) {
        validator.requireNotNullIllegalArgument(curAccId, "curAccId cannot be null");
        BankAccount bankAccount = bankAccountRepository
                .findById(curAccId)
                .orElseThrow(() -> new EntityNotFoundException("Счет клиента не найден"));

        bankAccount.setClosureReason(null);
        bankAccountRepository.save(bankAccount);

        return DeleteAccountClosureReasonResponseDto.builder()
                                                    .message("OK")
                                                    .build();
    }

    @Transactional
    public CreateBankAccountResponseDto createBankAccount(CreateBankAccountRequestDto createBankAccountRequestDto) {
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto,
                                                "request dto cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getAccountCurrency(),
                                                "request currency cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getClientId(),
                                                "request clientId cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getBankDetailsId(),
                                                "request bankDetailsId cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getLegalStatus(),
                                                "request legalStatus cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getOpenPurpose(),
                                                "request openPurpose cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getAccountCurrency(),
                                                "request currency cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getUnitCode(),
                                                "request unitCode cannot be null");
        validator.requireNotNullIllegalArgument(createBankAccountRequestDto.getTypeAccount(),
                                                "request typeAccount cannot be null");

        Currency currency = currencyRepository.findById(createBankAccountRequestDto.getCodeCurrency())
                                              .orElseThrow(() -> new InvalidReferenceException("Валюта не найдена"));
        ClientAccount clientAccount = clientAccountRepository.findById(createBankAccountRequestDto.getClientId())
                                                             .orElseThrow(() -> new InvalidReferenceException("Клиент не найден"));
        BankDetails bankDetails = bankDetailsRepository.findById(createBankAccountRequestDto.getBankDetailsId())
                                                       .orElseThrow(() -> new InvalidReferenceException("Реквизиты банка не найдены"));
        String bankAccountNumber = createBankAccountNumber(
                createBankAccountRequestDto.getLegalStatus(),
                createBankAccountRequestDto.getOpenPurpose(),
                createBankAccountRequestDto.getAccountCurrency(),
                createBankAccountRequestDto.getUnitCode(),
                bankDetails.getBic(),
                bankAccountRepository.getNextValueAccountSeq()
        );

        OffsetDateTime commissionDate = OffsetDateTime.now()
                                                      .plusMonths(1)
                                                      .withDayOfMonth(25)
                                                      .withHour(9)
                                                      .withMinute(0)
                                                      .withSecond(0)
                                                      .withNano(0);

        BankAccount bankAccount = BankAccount.builder()
                                             .clientAccount(clientAccount)
                                             .currency(currency)
                                             .bankDetails(bankDetails)
                                             .accountNumber(bankAccountNumber)
                                             .typeAccount(createBankAccountRequestDto.getTypeAccount())
                                             .status(createBankAccountRequestDto.getStatus())
                                             .commissionRepaymentDate(commissionDate)
                                             .build();
        bankAccount = bankAccountRepository.save(bankAccount);
        kafkaSenderServiceOutbox.sendStatusChangedMessage(bankAccount, kafkaMessageMapper.getBodyFrom(bankAccount));
        return CreateBankAccountResponseDto.builder().message("Счет " + bankAccountNumber + " успешно создан").build();
    }

    @Override
    @Transactional
    public CloseBankAccountResponseDto closeBankAccount(UUID currAccId) {

        validator.requireNotNullIllegalArgument(currAccId, "currAccId cannot be null");

        BankAccount bankAccount = bankAccountRepository.findById(currAccId)
                                                       .orElseThrow(() -> new NotFoundException("Счет не найден"));

        if (!Status.ACTIVE.equals(bankAccount.getStatus())
                && !Status.AWAITING_CONFIRMATION.equals(bankAccount.getStatus())) {
            throw new AccountConflictException("Закрытие счета невозможно. Недопустимый текущий статус счета");
        }

        // Проверка наличия средств
        if (bankAccount.getBalance().signum() > 0) {
            throw new AccountConflictException("Закрытие счета невозможно. Наличие средств на счете");
        }

        // Проверка задолженности
        if (bankAccount.getDebt()) {
            throw new AccountConflictException("Закрытие счета невозможно. Наличие задолженности на счете");
        }

        // Обновление счета
        bankAccount.setStatus(Status.CLOSED);
        bankAccount.setCloseDate(OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        bankAccountRepository.save(bankAccount);

        CloseBankAccountResponseDto response = new CloseBankAccountResponseDto();
        response.setStatus(bankAccount.getStatus().toString());
        response.setCloseDate(bankAccount.getCloseDate());
        response.setMessage("Счет успешно закрыт");
        response.setIsClosed(true);

        kafkaSenderServiceOutbox.sendStatusChangedMessage(bankAccount, kafkaMessageMapper.getBodyFrom(bankAccount));

        return response;
    }

    @Override
    public ClientAccountInfoResponseDto getClientAccountInfo(UUID curAccId) {
        validator.requireNotNullIllegalArgument(curAccId, "curAccId cannot be null");
        return bankAccountRepository
                .findClientAccountInfoByCurAccId(curAccId)
                .map(clientAccountMapper::toClientAccountInfo)
                .orElseThrow(() -> new EntityNotFoundException("Клиент с curAccId: " + curAccId + " не найден"));
    }

    @Override
    @Transactional
    public SendCloseApprovalResponseDto sendCloseApproval(UUID id) {
        validator.requireNotNullIllegalArgument(id, "id cannot be null");
        BankAccount bankAccount = bankAccountRepository.findById(id)
                                                       .orElseThrow(() -> new EntityNotFoundException("Счет с таким ID не найден."));
        bankAccount.setStatus(Status.UNDER_REVIEW);
        bankAccountRepository.save(bankAccount);
        kafkaSenderServiceOutbox.sendStatusChangedMessage(bankAccount, kafkaMessageMapper.getBodyFrom(bankAccount));
        return new SendCloseApprovalResponseDto(
                SendCloseApprovalResponseDto.StatusEnum.UNDER_REVIEW,
                "Счет отправлен на согласование начальнику");
    }

    @Override
    @Transactional
    public UpdateClosureReasonResponseDto updateClosureReasonAtomic(UUID id, Integer closureReason) {
        validator.requireNotNullIllegalArgument(id, "id cannot be null");
        ClosureReason reason = ClosureReason.builder()
                                            .id(closureReason)
                                            .build();
        if (bankAccountRepository.updateBankAccountClosureReasonId(id, reason) == 0) {
            throw new EntityNotFoundException("Счет с таким ID не найден.");
        }
        return new UpdateClosureReasonResponseDto(id, closureReason);
    }

    @Override
    public CurrentAccountInfoResponseDto getCurrentAccountInfo(UUID currAccId) {
        validator.requireNotNullIllegalArgument(currAccId, messageUtils.getMessage("error.bad.request", currAccId));

        BankAccount account = bankAccountRepository
                .findWithCurrencyByCurrAccId(currAccId)
                .orElseThrow(() -> new EntityNotFoundException(messageUtils.getMessage("error.account.not.found", currAccId)));

        ClientInfoDto client = clientService.getClientInfo(currAccId);

        return currentAccountMapper.toCurrentAccountInfoResponse(account, client);
    }

    @Transactional
    @Override
    public LockOrUnlockAccountResponseDto changeStatusAccount(
            LockOrUnlockAccountRequestDto lockOrUnlockAccountRequestDto) {

        validator.requireNotNullIllegalArgument(lockOrUnlockAccountRequestDto, "lockOrUnlockAccountRequestDto cannot be null");
        validator.requireNotNullIllegalArgument(lockOrUnlockAccountRequestDto.getStatus(), "status cannot be null");
        validator.requireNotNullIllegalArgument(lockOrUnlockAccountRequestDto.getCurrAccId(), "currAccId cannot be null");

        BankAccount bankAccount = bankAccountRepository
                .findById(lockOrUnlockAccountRequestDto.getCurrAccId())
                .orElseThrow(() -> new EntityNotFoundException(" Некорректный запрос. Проверьте параметры."));


        if (bankAccount.getStatus().toString().equals(Status.ACTIVE.toString())
                || bankAccount.getStatus().toString().equals(Status.BLOCKED.toString())) {
            if (!bankAccount.getStatus().toString().equals(lockOrUnlockAccountRequestDto.getStatus().toString())) {
                bankAccount.setStatus(Status.valueOf(lockOrUnlockAccountRequestDto.getStatus().toString()));
                bankAccountRepository.save(bankAccount);

                kafkaSenderServiceOutbox.sendStatusChangedMessage(bankAccount, kafkaMessageMapper.getBodyFrom(bankAccount));

                return bankAccountMapper
                        .bankAccountToLockOrUnlockAccountResponseDto(bankAccount)
                        .message(BankAccountUtils.buildStatusMessage(bankAccount))
                        .success(true);
            }
        }
        throw new ClientStatusConflictException(bankAccount.getStatus().toString(),
                                                "Текущий статус счёта не позволяет выполнить операцию.");
    }

    @Override
    @Transactional
    public ChangeRepaymentDateResponseDto changeRepaymentDate(ChangeRepaymentDateRequestDto changeRepaymentDateRequestDto) {
        validator.requireNotNullIllegalArgument(changeRepaymentDateRequestDto,
                                                "changeRepaymentDateRequestDto cannot be null");
        validator.requireNotNullIllegalArgument(changeRepaymentDateRequestDto.getCommissionRepaymentDate(),
                                                "commissionRepaymentDate cannot be null");
        validator.requireNotNullIllegalArgument(changeRepaymentDateRequestDto.getCurrAccId(),
                                                "currAccId cannot be null");

        if (changeRepaymentDateRequestDto.getCommissionRepaymentDate().isBefore(OffsetDateTime.now()) ||
                changeRepaymentDateRequestDto.getCommissionRepaymentDate().isAfter(OffsetDateTime.now().plusMonths(1))) {
            throw new IllegalArgumentException(
                    "Дата погашения комиссии не может иметь отличное значение от текущей даты больше, чем на 1 месяц");
        }

        if (!bankAccountRepository.existsById(changeRepaymentDateRequestDto.getCurrAccId())) {
            throw new EntityNotFoundException("Счет не найден");
        }
        bankAccountRepository.changeRepaymentDateById(
                changeRepaymentDateRequestDto.getCommissionRepaymentDate(),
                changeRepaymentDateRequestDto.getCurrAccId()
        );

        return ChangeRepaymentDateResponseDto.builder()
                                             .commissionRepaymentDate(changeRepaymentDateRequestDto.getCommissionRepaymentDate())
                                             .message("Данные успешно изменены")
                                             .build();
    }

    @Override
    public CheckTransactionsExistResponseDto checkTransactionsExist(UUID currAccId) {
        validator.requireNotNullIllegalArgument(currAccId, "currAccId cannot be null");
        if (!bankAccountRepository.existsById(currAccId)) {
            throw new EntityNotFoundException("Счет не найден");
        }
        return CheckTransactionsExistResponseDto.builder()
                                                .currAccId(currAccId)
                                                .hasTransactions(transactionAccountRepository.existsByBankAccount_CurrAccId(currAccId))
                                                .build();
    }


    private Map<String, Object> createKafkaMessageBody(BankAccount bankAccount) {
        Map<String, Object> body = new HashMap<>();
        switch (bankAccount.getStatus()) {
            case ACTIVE, UNDER_REVIEW, BLOCKED -> {
                body.put("currAccId", bankAccount.getCurrAccId().toString());
                body.put("accountNumber", bankAccount.getAccountNumber());
                body.put("openDate", offsetDateTimeToString(bankAccount.getOpenDate()));
                body.put("typeAccount", bankAccount.getTypeAccount().toString());
            }
            case AWAITING_CONFIRMATION -> {
                body.put("accountId", bankAccount.getAccountNumber());
                body.put("clientName", bankAccount.getClientAccount().getNameClient());
            }
            default -> throw new UnexpectedStatusException("Unknown status: " + bankAccount.getStatus());
        }

        return body;
    }


    @Override
    public ClientAccountResponseDto getActiveAccounts(UUID clientId, String status) {
        clientAccountRepository.findById(clientId)
                               .orElseThrow(() -> new NotFoundException("Клиент не найден"));

        List<ActiveClientAccountInfoProjection> activeClientAccountInfoProjections = bankAccountRepository
                .findActiveClientAccountInfoByClientId(clientId);

        if (activeClientAccountInfoProjections.isEmpty()) {
            return ClientAccountResponseDto.builder()
                                           .clientId(clientId)
                                           .hasActiveAccounts(false)
                                           .build();
        } else {
            List<ClientAccountInfo> accounts = activeClientAccountInfoProjections.stream()
                                                                                 .map(clientAccountMapper::toActiveClientAccountInfo)
                                                                                 .toList();

            return ClientAccountResponseDto.builder()
                                           .clientId(clientId)
                                           .hasActiveAccounts(true)
                                           .accounts(accounts)
                                           .build();
        }
    }

    @Override
    @Transactional
    public ApproveOrRejectAccountClosingDto approveOrRejectAccountClosing(ApproveOrRejectClosing action,
                                                                          ApproveOrRejectAccountClosingRequest approveOrRejectAccountClosingRequest) {
        validator.requireNotNullIllegalArgument(action, "action cannot be null");
        validator.requireNotNullIllegalArgument(approveOrRejectAccountClosingRequest, "request cannot be null");
        validator.requireNotNullIllegalArgument(approveOrRejectAccountClosingRequest.getAccountNumber(), "accountNumber cannot be null");

        BankAccount bankAccount = bankAccountRepository
                .findBankAccountByAccountNumber(approveOrRejectAccountClosingRequest.getAccountNumber())
                .orElseThrow(() -> new EntityNotFoundException("Счет клиента не найден"));

        String message = "";
        if (bankAccount.getStatus().equals(Status.UNDER_REVIEW)) {
            switch (action) {
                case APPROVE -> {
                    bankAccount.setStatus(Status.CLOSED);
                    bankAccount.setCloseDate(OffsetDateTime.now());
                    bankAccountRepository.save(bankAccount);
                    message = "Счет успешно закрыт";
                }

                case REJECT -> {
                    bankAccount.setStatus(Status.ACTIVE);
                    bankAccount.setClosureReason(null);
                    bankAccountRepository.save(bankAccount);
                    message = "Вы отклонили закрытие счета";
                }
            }
        } else
            throw new AccountNotAwaitingConfirmation("Account status is not UNDER_REVIEW");

        kafkaSenderServiceOutbox.sendStatusChangedMessage(bankAccount, kafkaMessageMapper.getBodyFrom(bankAccount));

        return ApproveOrRejectAccountClosingDto.builder()
                                               .accountNumber(approveOrRejectAccountClosingRequest.getAccountNumber())
                                               .closeDate(String.valueOf(bankAccount.getCloseDate()))
                                               .message(message)
                                               .status(ApproveOrRejectAccountClosingDto.StatusEnum.valueOf(bankAccount.getStatus().name()))
                                               .build();
    }

    @Override
    @Transactional
    public MainAccountAssignmentResponseDto setMainStatusCurrentAccount(UUID clientId, MainAccountAssignmentRequestDto requestDto) {
        BankAccount account = bankAccountRepository.findById(requestDto.getAccountId())
                                                   .orElseThrow(() -> new NotFoundException(
                                                           messageUtils.getMessage("error.account.not.found.by.id",
                                                                                   requestDto.getAccountId())));
        ClientAccount clientAccount = clientAccountRepository.findById(clientId)
                                                             .orElseThrow(() -> new InvalidReferenceException(
                                                                     messageUtils.getMessage("error.client.not.found.by.id", clientId)));
        if (!account.getStatus().equals(Status.ACTIVE)) {
            throw new BankAccountStatusException(messageUtils.getMessage("error.account.status.invalid"));
        }
        bankAccountRepository.setAsMainAccount(requestDto.getAccountId(), clientId);
        return MainAccountAssignmentResponseDto.builder()
                                               .message(messageUtils.getMessage("success.account.main.assigned"))
                                               .mainAccount(true)
                                               .build();
    }
}