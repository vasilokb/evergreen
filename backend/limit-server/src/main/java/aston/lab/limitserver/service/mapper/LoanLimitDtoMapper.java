package aston.lab.limitserver.service.mapper;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.dto.ApprovedAmountResponseDto;
import aston.lab.limitserver.dto.LimitInfoResponseDto;
import aston.lab.limitserver.dto.LimitResponseDto;
import aston.lab.limitserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.dto.feign.UpdateStatusRequestDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.EnrichLoanRequestResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanLimitDtoMapper {

    LimitResponseDto toLimitResponseDto(LoanLimit entity);

    LimitInfoResponseDto toLimitInfoResponseDto(LoanLimit entity);

    ApprovedAmountResponseDto toApprovedAmountResponseDto(LoanLimit entity);

    @Mapping(source = "enriched.requestId", target = "loanRequestId")
    @Mapping(source = "enriched.nameClient", target = "nameClient")
    @Mapping(source = "enriched.mainRequestId", target = "mainRequestId")
    @Mapping(source = "enriched.status", target = "status")
    @Mapping(source = "loanLimit.approvedAmount", target = "approvedAmount")
    @Mapping(source = "loanLimit.approvedTermMonths", target = "approvedTermMonths")
    LoanRequestApprovedStatusResponseDto toLoanRequestApprovedStatusResponseDto(
            EnrichLoanRequestResponseDto enriched, LoanLimit loanLimit);

    UpdateStatusRequestDto toUpdateStatusRequestDto(LoanLimit loanLimit);

    LimitSpecificInfoResponseDto toLimitSpecificInfoResponseDto(LoanLimit loanLimit);
}
