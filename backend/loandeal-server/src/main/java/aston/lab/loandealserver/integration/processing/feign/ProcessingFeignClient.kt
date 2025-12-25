package aston.lab.loandealserver.integration.processing.feign

import aston.lab.loandealserver.configuration.constant.HeaderName
import aston.lab.loandealserver.integration.processing.dto.request.SubRequestIdDto
import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto
import java.util.*
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader

@FeignClient(name = "orchestrator-server")
interface ProcessingFeignClient {

    @PostMapping("/api/v1.0/orchestrator/client-contact-details")
    fun retrieveClientContactDetailsBySubRequest(
        @RequestBody requestDto: SubRequestIdDto,
        @RequestHeader(HeaderName.X_REQUEST_ID) requestId: UUID
    ): ChannelNotificationDto
}
