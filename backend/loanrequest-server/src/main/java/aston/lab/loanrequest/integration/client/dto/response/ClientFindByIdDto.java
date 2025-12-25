package aston.lab.loanrequest.integration.client.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * DTO для поиска клиента по идентификатору
 */
@Data
@Builder
@AllArgsConstructor
public class ClientFindByIdDto {

    private String fullNameClient;

    private String inn;

    private String ogrn;

    private String nameClient;

    private String formOwnership;

    private String okved;

    private String businessVol;

    private String addressLegal;

    private String clientRepresentative;

    private Float revenue;

    private String managerId;

    private String manager;

    private String phoneNumber;

    private String currentAccount;

    private Boolean isActive;
}
