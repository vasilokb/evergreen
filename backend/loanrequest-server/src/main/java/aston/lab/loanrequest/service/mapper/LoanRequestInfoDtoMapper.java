package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface LoanRequestInfoDtoMapper {

    @Mapping(
            source = "formOwnership",
            target = "formOwnership",
            qualifiedByName = "formOwnershipToString")
    @Mapping(source = "purpose", target = "purpose", qualifiedByName = "purposeToString")
    @Mapping(source = "status", target = "status", qualifiedByName = "statusToString")
    LoanRequestInfoResponseDto toDto(LoanRequest entity);

    @Named("formOwnershipToString")
    default String formOwnershipToString(FormOwnership form) {
        return form != null ? form.getName() : null;
    }

    @Named("purposeToString")
    default String purposeToString(Purpose purpose) {
        return purpose != null ? purpose.getDescription() : null;
    }

    @Named("statusToString")
    default String statusToString(Status status) {
        return status != null ? status.getValue() : null;
    }
}
