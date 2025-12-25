package aston.lab.authorizationserver.notification.message.envelope.payload;

import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelopePayload;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfileUpdatePayload implements MessageEnvelopePayload {

    private UUID id;
    private String firstName;
    private String middleName;
    private String lastName;
    private LocalDate birthday;
    private String email;
    private String phoneNumber;
    private EmployeePhotoRequestDto photo;

    public boolean isEmpty() {
        return firstName == null &&
                middleName == null &&
                lastName == null &&
                birthday == null &&
                email == null &&
                phoneNumber == null &&
                photo == null;
    }
}
