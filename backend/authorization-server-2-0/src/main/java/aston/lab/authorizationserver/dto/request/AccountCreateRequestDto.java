package aston.lab.authorizationserver.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record AccountCreateRequestDto(
        @NotNull(message = "Поле Id не должно быть пустым")
        UUID employeeId,
        @Email
        @NotNull(message = "Email не может быть пустым")
        String email,
        @NotNull(message = "Поле Id не должно быть пустым")
        Long roleId,
        List<Long>additionalRoles
){}