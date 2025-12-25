package aston.lab.clientserver.dto.request;

import aston.lab.clientserver.validation.annotation.ValidUUID;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ClientRequestDto {

    @NotBlank(message = "ИНН клиента не может быть пустым")
    @Pattern(regexp = "^(\\d{10}|\\d{12})$", message = "ИНН клиента должен содержать только 10 или 12 цифр")
    @Schema(description = "ИНН клиента", example = "6321323773")
    private String inn;

    @NotBlank(message = "ОГРН клиента не может быть пустым")
    @Pattern(regexp = "^(\\d{13}|\\d{15})$", message = "ОГРН клиента должен содержать только 13 или 15 цифр")
    @Schema(description = "ОГРН Клиента", example = "1136320021200")
    private String ogrn;

    @ValidUUID
    @Schema(description = "Идентификатор собственности клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private String formOwnershipId;

    @NotBlank(message = "Полное наименование Клиента клиента не может быть пустым")
    @Size(max = 255)
    @Schema(description = "Полное наименование Клиента", example = "ИнструментТекстиль")
    private String fullNameClient;

    @NotBlank(message = "Сокращенное имя клиента не может быть пустым")
    @Size(max = 255)
    @Schema(description = "Сокращенное имя клиента", example = "ООО ИТекстиль")
    private String nameClient;

    @ValidUUID
    @Schema(description = "Идентификатор видов экономической деятельности",
            example = "123e4567-e89b-12d3-a456-426614174000")
    private String okvedId;

    @ValidUUID
    @Schema(description = "Идентификатор размера бизнеса у клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private String businessVolId;

    @Pattern(regexp = "^(\\d{0}|\\d{20})$", message = "Номер расчетного счёта клиента должен содержать 0 или 20 цифр")
    @Schema(description = "Номер расчетного счёта", example = "12345678901234567890")
    private String curAccId;

    @NotBlank(message = "Адрес не может быть пустым")
    @Schema(description = "Адрес", example = "Самарская область, г. Тольятти")
    private String addressLegal;

    @ValidUUID
    @Schema(description = "Идентификатор представителя клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private String clientRepresentativeId;

    @NotEmpty(message = "Список номеров телефона клиента не может быть пустым")
    @Schema(description = "Список номеров телефона клиента", example = "+73536402326, +79876543210")
    @Valid
    private List<@NotBlank(message = "Номер телефона не может быть пустым")
    @Pattern(regexp = "^\\+7[0-9]{10}$", message = "Номер телефона должен начинаться с +7 и состоять из 11 цифр, " +
            "включая код страны")
            String> telNumber;

    @ValidUUID
    @Schema(description = "Идентификатор менеджера клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private String managerId;

    @Schema(description = "Доход", example = "77.03")
    @Digits(integer = 19, fraction = 2, message = "Revenue должен быть числом, содержащим до 19 цифр до десятичной точки и ровно 2 цифры после нее.")
    private BigDecimal revenue;

    @ValidUUID
    @Schema(description = "Идентификатор категории клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private String categoryId;

}
