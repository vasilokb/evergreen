package ru.astondevs.evergreen.scoring_server.controller.feign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ConfigFeignClient {

    @Autowired
    public GatewayClient gatewayClient;

    @Autowired
    public AuthorizationClient authorizationClient;

    @Autowired
    public ClientClient clientClient;

    @Autowired
    public NotificationsClient notificationsClient;

    @Autowired
    public OrchestratorClient orchestratorClient;

}