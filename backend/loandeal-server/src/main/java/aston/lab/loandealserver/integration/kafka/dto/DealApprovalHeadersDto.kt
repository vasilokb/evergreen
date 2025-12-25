package aston.lab.loandealserver.integration.kafka.dto

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DealApprovalHeadersDto(
    val notificationID: String,
    val channel: String,
    val info: String? = null
)
