package aston.lab.loanrequest.demo.integration.kafka.message

import aston.lab.loanrequest.demo.integration.kafka.message.structure.Headers
import aston.lab.loanrequest.demo.integration.kafka.message.structure.Value
import com.fasterxml.jackson.annotation.JsonProperty

data class StatusChangedMsg(
    @JsonProperty("Key")
    var key: String? = null,
    @JsonProperty("Headers")
    var headers: Headers,
    @JsonProperty("Value")
    var value: Value,
    )