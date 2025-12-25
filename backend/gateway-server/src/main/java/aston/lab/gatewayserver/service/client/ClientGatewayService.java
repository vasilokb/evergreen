package aston.lab.gatewayserver.service.client;

import aston.lab.gatewayserver.config.feign.client.ClientServiceClient;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientGatewayService {

    private final ClientServiceClient clientServiceClient;

    public ResponseEntity<GatewayResponseDTO> searchClient(String inn, String ogrn) {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                searchClient(inn, ogrn).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> findClientById(UUID id) {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                findClientById(id).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> getClientsData(int page, int size, String sort, String order) {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                getClientsData(page, size, sort, order).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> getAllClientRepresentatives() {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                getAllClientRepresentatives().getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> getAllClientOkveds() {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                getAllClientOkveds().getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> findAllFormOwnerships(UUID userId, String userRole) {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                findAllFormOwnerships(userId, userRole).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> getAllBusinessVolumes() {

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                getAllBusinessVolumes().getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> updateClient(UUID clientId, Object clientRequestDto) {
        JsonNode requestNode = JsonDtoMapper.toGatewayJsonNode(clientRequestDto);

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                updateClient(clientId, requestNode).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> updateActivationStatus(Object request) {
        JsonNode requestNode = JsonDtoMapper.toGatewayJsonNode(request);

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                updateActivationStatus(requestNode).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> getManagersId(Object dto) {
        JsonNode requestNode = JsonDtoMapper.toGatewayJsonNode(dto);

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                getManagersId(requestNode).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> createClient(Object clientRequestDto, UUID requestEmployeeId) {
        JsonNode requestNode = JsonDtoMapper.toGatewayJsonNode(clientRequestDto);

        return ResponseEntity.ok(JsonDtoMapper.toGatewayResponseDTO(clientServiceClient.
                createClient(requestNode, requestEmployeeId).getBody()));
    }

}
