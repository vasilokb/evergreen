package aston.lab.currentaccount.integration.orchestrator.feign;

import aston.lab.currentaccount.integration.orchestrator.dto.ProcessingChannelNotificationResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "orchestrator-server")
public interface ProcessingServiceClient {
    @PostMapping("${orchestrator.endpoints.channel-notification}")
    ProcessingChannelNotificationResponseDto getChannelNotification(
            @RequestHeader("X-Request-ID") UUID requestId,
            @RequestBody List<UUID> clientIds);

}