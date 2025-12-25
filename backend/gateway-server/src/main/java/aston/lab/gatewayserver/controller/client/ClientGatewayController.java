package aston.lab.gatewayserver.controller.client;

import aston.lab.gatewayserver.constant.CustomHttpHeaders;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.exception.TokenRevokedException;
import aston.lab.gatewayserver.service.AuthorizedUserFilterService;
import aston.lab.gatewayserver.service.client.ClientGatewayService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/api/client/v1.0/")
public class ClientGatewayController {

    private final ClientGatewayService clientGatewayService;
    private final AuthorizedUserFilterService authorizedUserFilterService;

    @GetMapping("clients/search")
    public ResponseEntity<GatewayResponseDTO> searchClient(
            @RequestParam(name = "inn")
            @NotBlank(message = "ИНН клиента не может быть пустым")
            @Pattern(regexp = "^(\\d{10}|\\d{12})$", message = "ИНН клиента должен " +
                    "содержать только 10 или 12 цифр") String inn,
            @RequestParam(name = "ogrn")
            @NotBlank(message = "ОГРН клиента не может быть пустым")
            @Pattern(regexp = "^(\\d{13}|\\d{15})$", message = "ОГРН клиента должен " +
                    "содержать только 13 или 15 цифр") String ogrn) {

        ResponseEntity<GatewayResponseDTO> response = clientGatewayService.searchClient(inn, ogrn);

        //TODO перейти на куки и делалать валидацию EP по ролям
        String token = HttpHeaders.AUTHORIZATION.substring("Bearer ".length()).trim();
        if (!authorizedUserFilterService.validateAccessToken(token)) throw new TokenRevokedException();

        return ResponseEntity.status(response.getStatusCode())
                .headers(response.getHeaders())
                .body(response.getBody());
    }

    @GetMapping("clients/{id}")
    public ResponseEntity<GatewayResponseDTO> findClientById(
            @PathVariable
            @UUID(message = "Неверный формат UUID")
            UUID id) {
        return clientGatewayService.findClientById(id);
    }

    @GetMapping("clients")
    public ResponseEntity<GatewayResponseDTO> getClientsData(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "nameClient") String sort,
            @RequestParam(defaultValue = "ASC") String order) {
        return clientGatewayService.getClientsData(page, size, sort, order);
    }

    @GetMapping("clients/representative")
    public ResponseEntity<GatewayResponseDTO> getAllClientRepresentatives() {
        return clientGatewayService.getAllClientRepresentatives();
    }

    @GetMapping("clients/okveds")
    public ResponseEntity<GatewayResponseDTO> getAllClientOkveds() {
        return clientGatewayService.getAllClientOkveds();
    }

    @GetMapping("clients/formownerships")
    public ResponseEntity<GatewayResponseDTO> findAllFormOwnerships(
            @RequestHeader(name = CustomHttpHeaders.X_USER_ID)
            @UUID(message = "Неверный формат UUID") UUID userId,
            @RequestHeader(name = CustomHttpHeaders.X_USER_ROLE) String userRole) {
        return clientGatewayService.findAllFormOwnerships(userId, userRole);
    }

    @GetMapping("clients/business-volume")
    public ResponseEntity<GatewayResponseDTO> getAllBusinessVolumes() {
        return clientGatewayService.getAllBusinessVolumes();
    }

    @PatchMapping("clients/{clientId}")
    public ResponseEntity<GatewayResponseDTO> updateClient(
            @PathVariable
            @UUID(message = "Неверный формат UUID")
            UUID clientId,
            @RequestBody Object clientRequestDto) {
        return clientGatewayService.updateClient(clientId, clientRequestDto);
    }

    @PatchMapping("clients/activation-status")
    public ResponseEntity<GatewayResponseDTO> updateActivationStatus(
            @RequestBody Object request) {
        return clientGatewayService.updateActivationStatus(request);
    }

    @GetMapping("assignManager")
    public ResponseEntity<GatewayResponseDTO> getManagersId(
            @RequestBody Object dto) {
        return clientGatewayService.getManagersId(dto);
    }

    @PostMapping("clients")
    public ResponseEntity<GatewayResponseDTO> createClient(
            @RequestBody Object clientRequestDto,
            @RequestHeader(name = CustomHttpHeaders.X_USER_ID)
            @UUID(message = "Неверный формат UUID")
            UUID requestEmployeeId) {
        return clientGatewayService.createClient(clientRequestDto, requestEmployeeId);
    }

}
