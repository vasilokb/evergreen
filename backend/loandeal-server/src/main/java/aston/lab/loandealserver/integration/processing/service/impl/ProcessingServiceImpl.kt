package aston.lab.loandealserver.integration.processing.service.impl

import aston.lab.loandealserver.integration.processing.dto.request.SubRequestIdDto
import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto
import aston.lab.loandealserver.integration.processing.feign.ProcessingFeignClient
import aston.lab.loandealserver.integration.processing.service.ProcessingService
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class ProcessingServiceImpl(private val processingFeignClient: ProcessingFeignClient) :
    ProcessingService {

    override fun getChannelNotificationClient(subRequestId: String): ChannelNotificationDto {
        val requestId = UUID.randomUUID()
        val subRequestIdDto = SubRequestIdDto(subRequestId)
        return processingFeignClient.retrieveClientContactDetailsBySubRequest(
            subRequestIdDto,
            requestId
        )
    }
}
