package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.annotation.DateNotNull;
import aston.lab.authorizationserver.config.StrictBooleanDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
@DateNotNull
public record EmployeeDeletionRequestDto (

    @NotNull
    @JsonDeserialize(using = StrictBooleanDeserializer.class)
    Boolean isDeleted,

    LocalDate endDate
) {

}
