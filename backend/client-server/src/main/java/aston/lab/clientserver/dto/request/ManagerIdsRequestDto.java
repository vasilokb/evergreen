package aston.lab.clientserver.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ManagerIdsRequestDto {

    @NotNull(message = "Список ID менеджеров не может быть null")
    @Size(min = 1, message = "Список ID менеджеров не может быть пустым")
    private List<UUID> idList;

}
