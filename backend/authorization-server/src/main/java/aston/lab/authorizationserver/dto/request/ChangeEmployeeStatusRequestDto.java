package aston.lab.authorizationserver.dto.request;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeEmployeeStatusRequestDto {

    @NotNull
    AccountStatus status;

}
