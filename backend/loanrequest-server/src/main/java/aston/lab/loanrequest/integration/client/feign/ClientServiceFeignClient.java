package aston.lab.loanrequest.integration.client.feign;

import aston.lab.loanrequest.integration.client.dto.response.ClientFindByIdDto;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "client-server")
public interface ClientServiceFeignClient {

    @GetMapping("/client/v1.0/clients/{id}")
    ClientFindByIdDto getClient(@PathVariable UUID id);
}
