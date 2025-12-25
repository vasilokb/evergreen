package aston.lab.limitserver.integration.orchestrator.service.mapper;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.integration.orchestrator.dto.request.LimitExpirationNotificationDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LimitWithExpirationRequestDtoMapper {

    LimitExpirationNotificationDto toDto(LoanLimit loanLimit);
}
