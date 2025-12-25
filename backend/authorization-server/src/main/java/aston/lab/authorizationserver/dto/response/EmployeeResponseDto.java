package aston.lab.authorizationserver.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class EmployeeResponseDto {

    private UUID employeeId;

    private String firstName;

    private String middleName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private String status;

    private Boolean isDeleted;

    private String mainRole;

    private List<String> additionalRoles;

}