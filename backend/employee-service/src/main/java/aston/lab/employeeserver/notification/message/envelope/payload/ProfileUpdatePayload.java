package aston.lab.employeeserver.notification.message.envelope.payload;

import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.notification.message.envelope.MessageEnvelopePayload;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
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
        return firstName == null && middleName == null && lastName == null &&
                birthday == null && email == null && phoneNumber == null && photo == null;
    }
}