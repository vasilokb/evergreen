package aston.lab.loanrequest.dto.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BaseEvent {

    private String recipient;
    private String channel;
    private LimitStatusPreliminaryApprovedEvent.Body body;

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class Body {

        private String requestId;
        private Long mainRequestId;
        private String nameClient;
        private String status;
    }
}
