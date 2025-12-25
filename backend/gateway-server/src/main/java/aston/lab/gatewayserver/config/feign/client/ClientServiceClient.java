package aston.lab.gatewayserver.config.feign.client;

import aston.lab.gatewayserver.config.feign.FeignConfig;
import aston.lab.gatewayserver.constant.CustomHttpHeaders;
import com.fasterxml.jackson.databind.JsonNode;
import org.hibernate.validator.constraints.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "client-service",
        contextId = "clientServiceClientMain",
        url = "${gateway.services.client-service.base-url}",
        configuration = FeignConfig.class
)
public interface ClientServiceClient {

    @GetMapping("/api/client/v1.0/clients/search")
    ResponseEntity<JsonNode> searchClient(
            @RequestParam(name = "inn") String inn,
            @RequestParam(name = "ogrn") String ogrn);

    @GetMapping("/api/client/v1.0/clients/{id}")
    ResponseEntity<JsonNode> findClientById(@PathVariable UUID id);

    @GetMapping("/api/client/v1.0/clients")
    ResponseEntity<JsonNode> getClientsData(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "nameClient") String sort,
            @RequestParam(defaultValue = "ASC") String order);

    @GetMapping("/api/client/v1.0/clients/representative")
    ResponseEntity<JsonNode> getAllClientRepresentatives();

    @GetMapping("/api/client/v1.0/clients/okveds")
    ResponseEntity<JsonNode> getAllClientOkveds();

    @GetMapping("/api/client/v1.0/clients/formownerships")
    ResponseEntity<JsonNode> findAllFormOwnerships(
            @RequestHeader(name = CustomHttpHeaders.X_USER_ID) UUID userId,
            @RequestHeader(name = CustomHttpHeaders.X_USER_ROLE) String userRole);

    @GetMapping("/api/client/v1.0/clients/business-volume")
    ResponseEntity<JsonNode> getAllBusinessVolumes();

    @PatchMapping("/api/client/v1.0/clients/{clientId}")
    ResponseEntity<JsonNode> updateClient(
            @PathVariable UUID clientId,
            @RequestBody JsonNode clientRequestDto);

    @PatchMapping("/api/client/v1.0/clients/activation-status")
    ResponseEntity<JsonNode> updateActivationStatus(@RequestBody JsonNode request);

    @GetMapping("/api/client/v1.0/assignManager")
    ResponseEntity<JsonNode> getManagersId(@RequestBody JsonNode dto);

    @PostMapping("/api/client/v1.0/clients")
    ResponseEntity<JsonNode> createClient(
            @RequestBody JsonNode clientRequestDto,
            @RequestHeader(name = CustomHttpHeaders.X_USER_ID) UUID requestEmployeeId);

}

