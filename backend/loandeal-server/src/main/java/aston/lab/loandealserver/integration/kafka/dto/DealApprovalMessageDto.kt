package aston.lab.loandealserver.integration.kafka.dto

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DealApprovalMessageDto(
    val recipient: String,
    val channel: String,
    val info: String? = null,
    val body: DealApprovalBodyDto
)
