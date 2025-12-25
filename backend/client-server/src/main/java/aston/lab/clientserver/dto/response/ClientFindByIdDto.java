package aston.lab.clientserver.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
public class ClientFindByIdDto {
    @Schema(description = "ИНН клиента", example = "6321323773")
    private String inn;

    @Schema(description = "ОГРН Клиента", example = "1136320021200")
    private String ogrn;

    @Schema(description = "Полное наименование Клиента", example = "ИнструментТекстиль")
    private String fullNameClient;

    @Schema(description = "Сокращенное имя клиента", example = "ООО ИТекстиль")
    private String nameClient;

    @Schema(description = "Форма собственности", example = "Общество с ограниченной ответственностью")
    private String formOwnership;

    @Schema(description = "Сокращенное наименование формы собственности ", example = "ООО")
    private String formOwnershipAbb;

    @Schema(description = "Общероссийский классификатор видов экономической деятельности", example = "62.01")
    private String okved;

    @Schema(description = "Объем бизнеса", example = "Малое предприятие")
    private String businessVol;

    @Schema(description = "Адрес", example = "Самарская область, г. Тольятти")
    private String addressLegal;

    @Schema(description = "Представитель клиента", example = "Иванов Иван Иванович")
    private String clientRepresentative;

    @Schema(description = "Должность представителя", example = "Директор")
    private String job;

    @Schema(description = "Почта представителя клиента", example = "abc@gmail.com")
    private String email;

    @Schema(description = "Доход", example = "77.03")
    private BigDecimal revenue;

    @Schema(description = "Идентификатор менеджера клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    private String managerId;

    @Schema(description = "Список номеров телефона клиента", example = "+12345678912, +73536402326")
    private List<String> telNumber;

    @Schema(description = "Номер расчетного счёта", example = "12345678901234567890")
    private String curAccId;

    @Schema(description = "Статус клиента", example = "true")
    private Boolean isActive;

}