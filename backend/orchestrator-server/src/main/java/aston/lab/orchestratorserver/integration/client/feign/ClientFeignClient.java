package aston.lab.orchestratorserver.integration.client.feign;

import aston.lab.orchestratorserver.config.FeignConfig;
import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import feign.Headers;
import feign.Param;
import feign.RequestLine;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "client-server", configuration = FeignConfig.class)
public interface ClientFeignClient {

    @RequestLine("POST /api/v1.0/client-service/channel_notification")
    @Headers(HeaderName.X_REQUEST_ID + ": {requestId}")
    ResponseEntity<List<ChannelNotificationDto>> getChannelNotification(
            @RequestBody List<UUID> clientIds, @Param("requestId") UUID requestId);
}
