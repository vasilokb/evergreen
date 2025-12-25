package aston.lab.authorizationserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(name = "RoleDtoResponse", description = "Объект отображаемый на фронте")
public record RoleResponseDto(Long id, String roleName) {

}
