package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto;
import aston.lab.loanrequest.dto.UpdatedLoanRequestResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UpdatedDataDtoMapper {

    @Mapping(target = "termMonths", source = "termMonths", qualifiedByName = "shortToInteger")
    UpdatedLoanRequestResponseDto toDto(LoanRequest loanRequest);

    @Mapping(target = "status", source = "entity.status", qualifiedByName = "statusToStringValue")
    LoanRequestUnderReviewResponseDto mapToResponseDto(LoanRequest entity);

    @Named("shortToInteger")
    default Integer shortToInteger(Short value) {
        return value != null ? value.intValue() : 0;
    }

    @Named("statusToStringValue")
    default String statusToStringValue(Status status) {
        return status != null ? status.name() : null;
    }
}
