package aston.lab.loanrequest.integration.kafka;

import aston.lab.loanrequest.dto.LimitStatusPreliminaryApprovedRequestDto;
import aston.lab.loanrequest.dto.RequestStatusRejectedDto;

public interface KafkaProducerService {

    void sendKafkaMessage(LimitStatusPreliminaryApprovedRequestDto requestDto);

    void sendRejectedMessage(RequestStatusRejectedDto requestStatusRejectedDto);
}
