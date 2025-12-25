package aston.lab.currentaccount.service;

import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingDto;
import aston.lab.currentaccount.dto.ApproveOrRejectAccountClosingRequest;
import aston.lab.currentaccount.dto.ApproveOrRejectClosing;
import aston.lab.currentaccount.dto.BankAccountsInfoPageResponseDto;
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
import aston.lab.currentaccount.dto.UpdateClosureReasonResponseDto;

import java.util.UUID;

public interface BankAccountService {

    BankAccountsInfoPageResponseDto getInfoWithFiltering(BankAccountsInfoWithFilteringRequestDto filters);

    DeleteAccountClosureReasonResponseDto deleteAccountClosureReason(UUID curAccId);

    CreateBankAccountResponseDto createBankAccount(CreateBankAccountRequestDto createBankAccountRequestDto);

    CloseBankAccountResponseDto closeBankAccount(UUID currAccId);

    ClientAccountInfoResponseDto getClientAccountInfo(UUID currAccId);

    SendCloseApprovalResponseDto sendCloseApproval(UUID id);

    UpdateClosureReasonResponseDto updateClosureReasonAtomic(UUID id, Integer closureReason);

    CurrentAccountInfoResponseDto getCurrentAccountInfo(UUID currAccId);

    LockOrUnlockAccountResponseDto changeStatusAccount(LockOrUnlockAccountRequestDto lockOrUnlockAccountRequestDto);

    ChangeRepaymentDateResponseDto changeRepaymentDate(ChangeRepaymentDateRequestDto changeRepaymentDateRequestDto);

    CheckTransactionsExistResponseDto checkTransactionsExist(UUID currAccId);

    ApproveOrRejectAccountClosingDto approveOrRejectAccountClosing(ApproveOrRejectClosing action, ApproveOrRejectAccountClosingRequest approveOrRejectAccountClosingRequest);

    MainAccountAssignmentResponseDto setMainStatusCurrentAccount(UUID clientId, MainAccountAssignmentRequestDto requestDto);

    ClientAccountResponseDto getActiveAccounts(UUID clientId, String status);
}
