package aston.lab.authorizationserver.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmployeeRequestDto {

    // TODO: Такой большой объём данных можно сгруппировать в локальных классах для вложенного формата JSON

    @NotNull
    private String firstName;

    private String middleName;

    @NotNull
    private String lastName;

    @NotNull
    private String birthday;

    @NotNull
    private String startDate;

    @NotNull
    private UUID positionId;

    @NotNull
    private UUID managerId;

    @Email
    @NotNull(message = "Email не может быть пустым")
    private String email;

    @NotNull
    private String phoneNumber;

    @NotNull
    private String series;

    @NotNull
    private String numberPass;

    @NotNull
    private String issuedBy;

    @NotNull
    private String divisionCode;

    @NotNull
    private String registrationAddress;

    @NotNull
    private LocalDate createPass;

    @NotNull
    private Long mainRole;

    @JsonSetter(contentNulls = Nulls.SKIP)
    @Builder.Default
    private List<Long> additionalRoles = new ArrayList<>();

}
