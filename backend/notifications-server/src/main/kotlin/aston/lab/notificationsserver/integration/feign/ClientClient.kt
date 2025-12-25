package aston.lab.notificationsserver.integration.feign

import aston.lab.notificationsserver.dto.request.ClientChannelNotificationRequest
import aston.lab.notificationsserver.dto.response.ClientChannelNotificationResponse
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(
    name = "client-server",
    url = "\${app.client-service.url:}",
    path = "/api/v1"
)
interface ClientClient {

    @GetMapping("/client")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean?): Boolean

    /**
     * EP для запроса у client server информации для отправки уведомления
     * ChannelNotificationRequest - ДТО с UUID интересующей нас личности
     * ClientChannelNotificationResponse - ДТО в ответ с айди интересующей личности, ENUM канала связи и
     * строкой адреса/номера или другой инфы для отправки уведомления
     */
    @PostMapping("/channel_notification")
    fun getChannelNotification(@RequestBody request: List<ClientChannelNotificationRequest>): List<ClientChannelNotificationResponse>
}
