package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface LoanRequestLimitResponseDtoMapper {

    @Mapping(source = "loanRequest.requestId", target = "loanRequestId")
    @Mapping(source = "loanRequest.mainRequestId", target = "mainRequestId")
    @Mapping(source = "loanRequest.nameClient", target = "nameClient")
    @Mapping(source = "loanRequest.innClient", target = "innClient")
    @Mapping(source = "loanRequest.amount", target = "amount")
    @Mapping(source = "loanRequest.termMonths", target = "termMonths")
    @Mapping(source = "loanRequest.purpose", target = "purpose")
    @Mapping(source = "loanRequest.createDate", target = "createDate")
    @Mapping(source = "loanRequest.closeDate", target = "closeDate")
    @Mapping(source = "loanRequest.status", target = "status")
    @Mapping(source = "limit.approvedAmount", target = "approvedAmount")
    @Mapping(source = "limit.approvedTermMonths", target = "approvedTermMonths")
    LoanRequestLimitResponseDto loanRequestWithLimit(
            LoanRequest loanRequest, LimitFilteredResponseDto limit);

    @Named("mapApprovedAmount")
    default BigDecimal mapApprovedAmount(LimitFilteredResponseDto limit) {
        return limit != null && limit.getApprovedAmount() != null
                ? limit.getApprovedAmount()
                : null;
    }

    @Named("mapApprovedTermMonths")
    default Integer mapApprovedTermMonths(LimitFilteredResponseDto limit) {
        return limit != null && limit.getApprovedTermMonths() != null
                ? limit.getApprovedTermMonths()
                : null;
    }

    default String map(OffsetDateTime offsetDateTime) {
        return offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    default String mapPurpose(Purpose purpose) {
        return purpose != null ? purpose.getDescription() : null;
    }
}
