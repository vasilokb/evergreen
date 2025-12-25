package aston.lab.loandealserver.integration.processing.service

import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto

interface ProcessingService {

    fun getChannelNotificationClient(subRequestId: String): ChannelNotificationDto
}
