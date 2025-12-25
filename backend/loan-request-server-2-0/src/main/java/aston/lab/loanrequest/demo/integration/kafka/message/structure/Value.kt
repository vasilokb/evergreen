package aston.lab.loanrequest.demo.integration.kafka.message.structure

data class Value(
    var channel: String = "email",
    var recipient: String,
    var phoneNumber: String,
    var body: KafkaBody,
)