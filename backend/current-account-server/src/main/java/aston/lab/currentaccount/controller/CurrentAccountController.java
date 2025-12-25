package aston.lab.currentaccount.controller;

import aston.lab.currentaccount.api.CurrentAccountApi;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingDto;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingRequest;
import aston.lab.currentaccount.dto.ApproveOrRejectClosing;
import aston.lab.currentaccount.dto.BankAccountsInfoByInnRequestDto;
import aston.lab.currentaccount.dto.BankAccountsInfoPageResponseDto;
import aston.lab.currentaccount.dto.BankAccountsInfoResponseDto;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateRequestDto;
import aston.lab.currentaccount.dto.ChangeRepaymentDateResponseDto;
import aston.lab.currentaccount.dto.CheckTransactionsExistResponseDto;
import aston.lab.currentaccount.dto.ClientAccountInfoResponseDto;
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
import aston.lab.currentaccount.dto.SendCloseApprovalResponseDto;
import aston.lab.currentaccount.dto.UpdateClosureReasonRequestDto;
import aston.lab.currentaccount.dto.UpdateClosureReasonResponseDto;
import aston.lab.currentaccount.service.BankAccountService;
import aston.lab.currentaccount.service.ClientAccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("${service.base-url}")
public class CurrentAccountController implements CurrentAccountApi {

    private final BankAccountService bankAccountService;
    private final ClientAccountService clientAccountService;

    @Override
    public ResponseEntity<BankAccountsInfoPageResponseDto> getBankAccountsInfoWithFiltering(
            @NotNull @RequestHeader UUID requestId,
            @Valid @RequestBody BankAccountsInfoWithFilteringRequestDto filters) {
        log.info("Controller call [getBankAccountsInfoWithFiltering] with requestId={}, currAccId={}", requestId, filters);
        BankAccountsInfoPageResponseDto infoWithFiltering = bankAccountService.getInfoWithFiltering(filters);
        if (infoWithFiltering.getData().isEmpty()) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.ok(infoWithFiltering);
        }
    }

    @Override
    public ResponseEntity<BankAccountsInfoResponseDto> getBankAccountsInfoByInn(
            @Valid @RequestBody BankAccountsInfoByInnRequestDto requestDto) {
        return ResponseEntity.ok(clientAccountService.getBankAccountInfoByInn(requestDto));
    }

    @Override
    public ResponseEntity<CreateBankAccountResponseDto> createBankAccount(
            @Valid @RequestBody CreateBankAccountRequestDto createBankAccountRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                bankAccountService.createBankAccount(createBankAccountRequestDto));
    }

    @Override
    public ResponseEntity<DeleteAccountClosureReasonResponseDto> deleteAccountClosureReason(@PathVariable UUID currAccId) {
        return ResponseEntity.ok(bankAccountService.deleteAccountClosureReason(currAccId));
    }

    @Override
    public ResponseEntity<ClientAccountInfoResponseDto> getClientAccountInfo(
            @PathVariable("curAccId") UUID curAccId,
            @RequestHeader UUID requestId) {
        log.info("Получен запрос с requestId: {}", requestId);
        return ResponseEntity.ok(bankAccountService.getClientAccountInfo(curAccId));
    }

    @Override
    public ResponseEntity<SendCloseApprovalResponseDto> sendCloseApprovalById(@PathVariable UUID currAccId) {
        return ResponseEntity.ok(bankAccountService.sendCloseApproval(currAccId));
    }

    @Override
    public ResponseEntity<UpdateClosureReasonResponseDto> updateClosureReasonId(
            @PathVariable UUID currAccId,
            @NotNull @RequestHeader UUID requestId,
            @Valid @RequestBody UpdateClosureReasonRequestDto dto) {
        log.info("Controller call [updateClosureReasonId] with requestId={}, currAccId={}, dto={}", requestId, currAccId, dto);
        return ResponseEntity.ok(bankAccountService.updateClosureReasonAtomic(currAccId, dto.getClosureReasonId()));
    }

    @Override
    public ResponseEntity<CurrentAccountInfoResponseDto> getCurrentAccountInfoByCurrAccId(@PathVariable UUID currAccId) {
        return ResponseEntity.ok(bankAccountService.getCurrentAccountInfo(currAccId));
    }

    @Override
    public ResponseEntity<CloseBankAccountResponseDto> closeBankAccount(@PathVariable UUID currAccId) {
        return ResponseEntity.ok(bankAccountService.closeBankAccount(currAccId));
    }

    @Override
    public ResponseEntity<LockOrUnlockAccountResponseDto> accountLockOrUnlock(
            @Valid @RequestBody LockOrUnlockAccountRequestDto lockOrUnlockAccountRequestDto) {
        return ResponseEntity.ok(bankAccountService.changeStatusAccount(lockOrUnlockAccountRequestDto));
    }

    @Override
    public ResponseEntity<ChangeRepaymentDateResponseDto> accountChangeRepaymentDate(
            @Valid @RequestBody ChangeRepaymentDateRequestDto changeRepaymentDateRequestDto) {
        return ResponseEntity.ok(bankAccountService.changeRepaymentDate(changeRepaymentDateRequestDto));
    }

    @Override
    public ResponseEntity<CheckTransactionsExistResponseDto> checkTransactionsExist(
            @NotNull @RequestHeader UUID requestId,
            @PathVariable UUID currAccId) {
        log.info("Controller call [checkTransactionsExist] with requestId={}, currAccId={}", requestId, currAccId);
        return ResponseEntity.ok(bankAccountService.checkTransactionsExist(currAccId));
    }

    @Override
    public ResponseEntity<ApproveOrRejectAccountClosingDto> approveOrRejectAccountClosing(
            @PathVariable ApproveOrRejectClosing action,
            @RequestBody ApproveOrRejectAccountClosingRequest approveOrRejectAccountClosingRequest) {
        return ResponseEntity.ok(bankAccountService.approveOrRejectAccountClosing(action, approveOrRejectAccountClosingRequest));
    }

    @Override
    public ResponseEntity<MainAccountAssignmentResponseDto> setMainCurrentAccount(
            @RequestHeader("clientId") UUID clientId,
            @RequestHeader("requestId") UUID requestId,
            @RequestBody MainAccountAssignmentRequestDto requestDto) {
        log.info("Получен запрос с requestId: {}", requestId);
        return ResponseEntity.ok(bankAccountService
                                         .setMainStatusCurrentAccount(clientId, requestDto));
    }

    @Override
    public ResponseEntity<ClientAccountResponseDto> getActiveClientAccounts(UUID clientId, String status) {
        return ResponseEntity.ok(bankAccountService.getActiveAccounts(clientId, status));
    }

}
