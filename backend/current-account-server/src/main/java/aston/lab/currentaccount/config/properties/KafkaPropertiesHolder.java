package aston.lab.currentaccount.config.properties;
import aston.lab.currentaccount.data.constant.Status;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;


@Component
public class KafkaPropertiesHolder {

    @Autowired
    private KafkaProperties kafkaProperties;

    @Getter
    private Map<Status,String> accountStatusTopics;

    @Getter
    private String paymentTransferCompletedTopic;

    @Getter
    private String deleteAcceptTopic;


    @PostConstruct
    public void init() {
        Map<Status, String> topicsGotFromProps = new HashMap<>();
        topicsGotFromProps.put(Status.ACTIVE, kafkaProperties.getTopics().getCurrentAccountStatusActive().getName());
        topicsGotFromProps.put(Status.BLOCKED, kafkaProperties.getTopics().getCurrentAccountStatusBlocked().getName());
        topicsGotFromProps.put(Status.CLOSED, kafkaProperties.getTopics().getCurrentAccountStatusClosed().getName());
        topicsGotFromProps.put(Status.AWAITING_CONFIRMATION, kafkaProperties.getTopics().getCurrentAccountStatusWaiting().getName());
        topicsGotFromProps.put(Status.UNDER_REVIEW, kafkaProperties.getTopics().getCurrentAccountStatusUnderReview().getName());
        accountStatusTopics = topicsGotFromProps;
        paymentTransferCompletedTopic = kafkaProperties.getTopics().getPaymentTransferCompleted().getName();
        deleteAcceptTopic = kafkaProperties.getTopics().getCurrentAccountDeleteAccept().getName();
    }
}
