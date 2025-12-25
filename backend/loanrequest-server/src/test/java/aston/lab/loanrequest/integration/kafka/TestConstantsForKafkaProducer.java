package aston.lab.loanrequest.integration.kafka;

import java.util.UUID;

public class TestConstantsForKafkaProducer {

    public static final String APPROVED_TOPIC = "test.limit.status.preliminary-approved";
    public static final String REJECTED_TOPIC = "test.request.status.rejected";
    public static final UUID REQUEST_ID = UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");
    public static final String RECIPIENT = "test@example.com";
    public static final String CHANNEL = "email";
    public static final Long MAIN_REQUEST_ID = 12345L;
    public static final String NAME_CLIENT = "ООО 'ИТехнологии'";
}
