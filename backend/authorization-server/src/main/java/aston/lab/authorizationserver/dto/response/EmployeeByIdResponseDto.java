package aston.lab.authorizationserver.dto.response;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class EmployeeByIdResponseDto {

    private String lastName;

    private String firstName;

    private String middleName;

    private LocalDate birthday;

    private String email;

    private String phoneNumber;

    private String photoUri;

    private UUID employeeId;

    private LocalDate startDateJob;

    private LocalDate endDateJob;

    private String position;

    private Boolean isDeleted;

    private AccountStatus status;

    private String mainRole;

    private List<String> additionalRoles;

}