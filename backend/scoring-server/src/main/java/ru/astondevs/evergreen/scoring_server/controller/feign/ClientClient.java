package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "client-server")
public interface ClientClient {

    @GetMapping("/api/v1/client")
    boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check);

}