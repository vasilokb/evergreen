package aston.lab.clientserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record BusinessVolumeResponseDto(

        @Schema(description = "Уникальный идентификатор", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Выбранный объем бизнеса", example = "Средний бизнес")
        String category
) {
}
