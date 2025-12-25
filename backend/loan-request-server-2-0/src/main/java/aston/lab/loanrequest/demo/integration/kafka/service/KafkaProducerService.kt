package aston.lab.loanrequest.demo.integration.kafka.service

import aston.lab.loanrequest.demo.configuration.kafka.Topic
import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import java.util.*

interface KafkaProducerService {

    fun sendMessageIntoResponseStatusTopic(kafkaBody: KafkaBody, clientId: UUID, topic: Topic)
}