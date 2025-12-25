package aston.lab.loanrequest.demo.exception

class KafkaTopicNotExistException: RuntimeException{

    constructor(): super("Topic Not Exist")

    constructor(message: String): super(message)

    constructor(message: String, cause: Throwable): super(message, cause)

}