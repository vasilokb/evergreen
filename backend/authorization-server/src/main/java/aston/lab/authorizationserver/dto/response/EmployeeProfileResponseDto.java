package aston.lab.authorizationserver.dto.response;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class EmployeeProfileResponseDto {

    private UUID employeeId;

    private String firstName;

    private String middleName;

    private String lastName;

    private LocalDate birthday;

    private String position;

    private String email;

    private String phoneNumber;

    private String role;

    private AccountStatus status;

    private List<String> availableRoles;

    private String photoUri;

}

