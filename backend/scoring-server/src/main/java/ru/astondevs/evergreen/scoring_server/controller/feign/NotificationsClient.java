package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "notifications-server")
public interface NotificationsClient {

    @GetMapping("/api/v1/notifications")
    boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check);

}

