package aston.lab.gatewayserver.config.feign.bki;

import aston.lab.gatewayserver.config.feign.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "bki-service",
        url = "${gateway.services.bki-service.base-url}",
        configuration = FeignConfig.class
)
public interface BkiClient {

    @PostMapping(consumes = "text/xml", produces = "text/xml")
    String getCreditHistory(@RequestBody String soapRequest);

}
