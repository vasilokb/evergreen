package aston.lab.gatewayserver.util;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.dto.response.TokenValidationResponseDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import static java.util.Arrays.stream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class JsonDtoMapper {

    public static GatewayResponseDTO toGatewayResponseDTO(JsonNode jsonNode) {
        return GatewayResponseDTO.builder()
                .payload(jsonNode != null ? jsonNode : NullNode.getInstance())
                .dateTime(LocalDateTime.now())
                .build();
    }

    public static JsonNode toGatewayJsonNode(Object o) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.valueToTree(o);
    }

    public static TokenValidationResponseDto toTokenValidationResponseDto(JsonNode jsonNode) {
        return TokenValidationResponseDto.builder()
                .accountId(jsonNode.has("accountId") ? jsonNode.get("accountId").asText() : null)
                .roles(parseRoles(jsonNode.get("roles"))) // Парсим массив roles
                .build();
    }

    private static List<String> parseRoles(JsonNode rolesNode) {
        if (rolesNode == null || !rolesNode.isArray()) {
            return List.of();
        }

        return StreamSupport.stream(rolesNode.spliterator(), false)
                .map(JsonNode::asText)
                .toList();
    }

}
