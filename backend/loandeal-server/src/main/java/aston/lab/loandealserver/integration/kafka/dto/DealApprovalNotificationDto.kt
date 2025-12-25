package aston.lab.loandealserver.integration.kafka.dto

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DealApprovalNotificationDto(
    val key: String? = null,
    val headers: DealApprovalHeadersDto,
    val value: DealApprovalMessageDto
)
