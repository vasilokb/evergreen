package aston.lab.loanrequest.demo.exception

class KafkaMessageNotSentException(
    message: String? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause)