package aston.lab.currentaccount.integration.client.feign;

import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "client-server"
)
public interface ClientServiceClient {
    @GetMapping("/api/v1.0/client-service/clients/{clientId}")
    ClientInfoDto getClientById(@PathVariable UUID clientId);

}
