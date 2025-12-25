package aston.lab.clientserver.kafka;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@Builder
public class WelcomeNotificationBody extends MessageBody {

    private final String nameClient;
    private final String fullName;
    private final String inn;
    private final String ogrn;

}
