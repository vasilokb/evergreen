package aston.lab.clientserver.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientPageRequestDto {

    @Min(value = 1, message = "Минимальный номер страницы - 1")
    private int page = 1;

    @Min(value = 1, message = "Минимальное количество записей на страницу - 1")
    private int size = 10;

    @Pattern(regexp = "(?i)ASC|DESC", message = "Недопустимое значение сортировки: должно быть ASC или DESC")
    private String sortClientName = "ASC";

    @Pattern(regexp = "(?i)true|false", message = "Недопустимое значение isActive")
    private String isActive = "true";

}