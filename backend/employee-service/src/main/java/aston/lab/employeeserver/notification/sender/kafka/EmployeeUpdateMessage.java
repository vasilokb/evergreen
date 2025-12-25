package aston.lab.employeeserver.notification.sender.kafka;

import aston.lab.employeeserver.notification.NotificationMessage;
import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class EmployeeUpdateMessage implements NotificationMessage {

    private UUID id;
    private String firstName;
    private String middleName;
    private String lastName;
    private LocalDate birthday;
    private String email;
    private String phoneNumber;
    private MultipartFile photo;

}