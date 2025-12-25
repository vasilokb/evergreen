package aston.lab.clientserver.utility;

import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.data.model.ClientRepresentative;
import aston.lab.clientserver.data.model.FormOwnership;
import aston.lab.clientserver.data.model.Okved;
import aston.lab.clientserver.data.model.TelNumber;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientFindByIdDto;
import aston.lab.clientserver.dto.response.ClientFindByInnAndOgrnResponseDto;
import aston.lab.clientserver.dto.response.ClientItem;
import aston.lab.clientserver.dto.response.ClientPageResponseDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import aston.lab.clientserver.dto.response.ClientSearchResponseDto;
import aston.lab.clientserver.dto.response.FormOwnershipDto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TestUtils {

    public static UUID clientId = UUID.randomUUID();
    public static UUID clientId2 = UUID.randomUUID();
    public static ClientRequestDto clientRequestDto = new ClientRequestDto();
    public static String userId = "testUser";
    public static String userRole = "ADMIN";
    public static Client client;
    public static Client client2;
    public static ClientResponseDto clientResponseDto;
    public static ClientPageResponseDto clientPageResponseDto1;
    public static ClientPageResponseDto clientPageResponseDto2;
    public static ClientPageResponseDto clientPageResponseDto3;
    public static ClientPageResponseDto clientPageResponseDto4;
    public static ClientSearchResponseDto clientSearchResponseDto;
    public static List<ClientItem> clientItemList;

    public TestUtils() {
        setUp();
    }

    public static void setUp() {
        clientRequestDto.setNameClient("Test Client");
        clientRequestDto.setInn("1234567890");

        // Создаем зависимые объекты для Client
        FormOwnership formOwnership = new FormOwnership();
        formOwnership.setId(UUID.randomUUID());
        formOwnership.setName("ООО");
        formOwnership.setFullName("OOO Test");

        Okved okved = new Okved();
        okved.setId(UUID.randomUUID());
        okved.setCode("12.34");
        okved.setName("Name");

        BusinessVolume businessVolume = new BusinessVolume();
        businessVolume.setId(UUID.randomUUID());
        businessVolume.setCategory("Малый бизнес");

        ClientRepresentative clientRepresentative = new ClientRepresentative();
        clientRepresentative.setId(UUID.randomUUID());
        clientRepresentative.setFullName("John Smith");
        clientRepresentative.setJobTitle("John");
        clientRepresentative.setEmail("john.smith@gmail.com");

        List<TelNumber> telNumbers = new ArrayList<>();
        TelNumber telNumber = new TelNumber();
        telNumber.setId(UUID.randomUUID());
        telNumber.setNumber("+88005553535");
        telNumbers.add(telNumber);

        // Создаем Client с заполненными данными
        client = Client.builder()
                .id(clientId)
                .inn("6321322525")
                .ogrn("1136320021512")
                .formOwnershipId(formOwnership)
                .fullNameClient("Test Client Full Name")
                .nameClient("Old Test Client")
                .okvedId(okved)
                .businessVolId(businessVolume)
                .curAccId("123456789101112")
                .addressLegal("Test Address")
                .clientRepresentativeId(clientRepresentative)
                .managerId(UUID.randomUUID())
                .revenue(BigDecimal.valueOf(1000000.0))
                .startDate(LocalDateTime.now().minusDays(30))
                .updatedAt(LocalDateTime.now())
                .employeeId(UUID.randomUUID())
                .endDate(null)
                .isActive(true)
                .telNumbers(telNumbers)
                .build();

        // Создаем Client2 с заполненными данными
        client2 = Client.builder()
                .id(clientId2)
                .inn("9876543210")
                .ogrn("1122334455")
                .formOwnershipId(formOwnership)
                .fullNameClient("Another Client")
                .nameClient("Old Test Client2")
                .okvedId(okved)
                .businessVolId(businessVolume)
                .curAccId("123456789101112")
                .addressLegal("Test Address2")
                .clientRepresentativeId(clientRepresentative)
                .managerId(UUID.randomUUID())
                .revenue(BigDecimal.valueOf(1000000.0))
                .startDate(LocalDateTime.now().minusDays(30))
                .updatedAt(LocalDateTime.now())
                .employeeId(UUID.randomUUID())
                .endDate(null)
                .isActive(true)
                .telNumbers(telNumbers)
                .build();

        clientResponseDto = new ClientResponseDto(); // Initialize with necessary data
        clientResponseDto.setClientId(clientId);
        clientResponseDto.setNameClient("Test Client");
        clientResponseDto.setInn("1234567890");

        clientPageResponseDto1 = ClientPageResponseDto.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .nameClient("ООО ИТекстиль")
                .isActive(true)
                .build();

        clientPageResponseDto2 = ClientPageResponseDto.builder()
                .inn("7321323773")
                .ogrn("2136320021200")
                .nameClient("ПАО Газпром")
                .isActive(true)
                .build();

        clientPageResponseDto3 = ClientPageResponseDto.builder()
                .inn(client.getInn())
                .ogrn(client.getOgrn())
                .nameClient(client.getNameClient())
                .isActive(client.getIsActive())
                .build();

        clientPageResponseDto4 = ClientPageResponseDto.builder()
                .inn(client2.getInn())
                .ogrn(client2.getOgrn())
                .nameClient(client2.getNameClient())
                .isActive(client2.getIsActive())
                .build();

        clientItemList = List.of(
                ClientItem.builder()
                        .clientName("ООО 'ИТекстиль'")
                        .inn("1231231231")
                        .ogrn("1414141414141")
                        .isActive(true)
                        .build(),
                ClientItem.builder()
                        .clientName("ООО 'Рога и копыта'")
                        .inn("1212121212")
                        .ogrn("1478523693698")
                        .isActive(false)
                        .build()
        );

        clientSearchResponseDto = ClientSearchResponseDto.builder()
                .clients(clientItemList)
                .build();
    }

    public static ClientSearchResponseDto createClientSearchResponseDto(List<Client> clients) {
        List<ClientItem> clientItems = clients.stream()
                .map(client -> ClientItem.builder()
                        .clientName(client.getNameClient())
                        .inn(client.getInn())
                        .ogrn(client.getOgrn())
                        .isActive(client.getIsActive())
                        .build())
                .collect(Collectors.toList());
        return ClientSearchResponseDto.builder()
                .clients(clientItems)
                .build();
    }

    public static ClientSearchResponseDto createEmptyClientSearchResponseDto() {
        return ClientSearchResponseDto.builder()
                .clients(Collections.emptyList())
                .build();
    }

    public static List<FormOwnershipDto> formOwnershipDtoList =
            List.of(
                    new FormOwnershipDto("b2b145c9-95d6-4dbc-938c-1f4fea2f5922",
                            "Общество с ограниченной ответственностью",
                            "ООО"),
                    new FormOwnershipDto("e6c88dac-7b91-4f21-87ea-a55b3bee15f3",
                            "Индивидуальный предприниматель",
                            "ИП"),
                    new FormOwnershipDto("6d35eac8-a289-44df-b1c1-4cbd65687bd8",
                            "Акционерное общество",
                            "АО")
            );
    public static List<FormOwnership> formOwnershipList =
            List.of(
                    new FormOwnership(UUID.randomUUID(),
                            "Общество с ограниченной ответственностью",
                            "ООО"),
                    new FormOwnership(UUID.randomUUID(),
                            "Индивидуальный предприниматель",
                            "ИП"),
                    new FormOwnership(UUID.randomUUID(),
                            "Акционерное общество",
                            "АО")
            );


//    public static RequestClientDto requestClientDto = RequestClientDto.builder()
//            .inn("6321323773")
//            .ogrn("11363200L")
//            .formOwnershipId("123e4567-e89b-12d3-a456-426614174001")
//            .fullNameClient("ИнструментТекстиль")
//            .nameClient("ООО ИТекстиль")
//            .okvedId("123e4567-e89b-12d3-a456-426614174020")
//            .businessVolId("123e4567-e89b-12d3-a456-426614174003")
//            .curAccId("55084002941471644000")
//            .addressLegal("Самарская область, г. Тольятти")
//            .clientRepresentativeId("123e4567-e89b-12d3-a456-426614174004")
//            .telNumber(List.of("12345678912", "73536402326"))
//            .managerId("123e4567-e89b-12d3-a456-426614174005")
//            .revenue(BigDecimal.valueOf(77.03))
//            .build();

    public static ClientResponseDto responseClientDto = ClientResponseDto.builder()
            .inn("6321323773")
            .ogrn("11363200L")
            .formOwnershipId(UUID.fromString("123e4567-e89b-12d3-a456-426614174001"))
            .fullNameClient("ИнструментТекстиль")
            .nameClient("ООО ИТекстиль")
            .okvedId(UUID.fromString("123e4567-e89b-12d3-a456-426614174020"))
            .businessVolId(UUID.fromString("123e4567-e89b-12d3-a456-426614174003"))
            .curAccId("55084002941471644000")
            .addressLegal("Самарская область, г. Тольятти")
            .clientRepresentativeId(UUID.fromString("123e4567-e89b-12d3-a456-426614174004"))
            .telNumber(List.of("12345678912", "73536402326"))
            .managerId(UUID.fromString("123e4567-e89b-12d3-a456-426614174005"))
            .revenue(BigDecimal.valueOf(77.03))
            .build();

    public static ClientFindByInnAndOgrnResponseDto responseDto = ClientFindByInnAndOgrnResponseDto.builder()
            .clientRepresentativeId(UUID.fromString("f40b55ab-f9ce-488b-8d36-3615b2599487"))
            .addressLegal("445047, Самарская область, г. Тольятти, Тополиная ул.,влд 1а, ком.53")
            .fullNameClient("Общество с ограниченной ответственностью ИнструментТекстиль")
            .nameClient("ООО ИнструментТекстиль")
            .businessVolId(UUID.fromString("f40b55ab-f9ce-488b-8d36-3615b2599487"))
            .formOwnershipId(UUID.fromString("f40b55ab-f9ce-488b-8d36-3615b2599487"))
            .okvedId(UUID.fromString("f40b55ab-f9ce-488b-8d36-3615b2599487"))
            .curAccId("40702810000000000001")
            .revenue(BigDecimal.valueOf(50.5))
            .telNumber(List.of("+12345678912", "+98765432198"))
            .managerId(UUID.fromString("f40b55ab-f9ce-488b-8d36-3615b2599487"))
            .isActive(true)
            .inn("6321322525")
            .ogrn("1136320021512")
            .build();

    public static ClientFindByIdDto clientFindByIdDto = ClientFindByIdDto.builder()
            .clientRepresentative("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .addressLegal("445047, Самарская область, г. Тольятти, Тополиная ул.,влд 1а, ком.53")
            .fullNameClient("Общество с ограниченной ответственностью ИнструментТекстиль")
            .nameClient("ООО ИнструментТекстиль")
            .businessVol("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .formOwnership("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .okved("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .curAccId("40702810000000000001")
            .revenue(BigDecimal.valueOf(50.5f))
            .telNumber(List.of("+12345678912", "+98765432198"))
            .managerId("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .isActive(true)
            .inn("6321322525")
            .ogrn("1136320021512")
            .build();

    public static ClientFindByIdDto clientFindByIdDto2 = ClientFindByIdDto.builder()
            .clientRepresentative("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .addressLegal("445047, Самарская область, г. Тольятти, Тополиная ул.,влд 1а, ком.53")
            .fullNameClient("Общество с ограниченной ответственностью ИнструментТекстиль")
            .nameClient("ООО ИнструментТекстиль")
            .businessVol("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .formOwnership("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .okved("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .curAccId("40702810000000000001")
            .revenue(BigDecimal.valueOf(50.5))
            .telNumber(List.of("+12345678912", "+98765432198"))
            .managerId("f40b55ab-f9ce-488b-8d36-3615b2599487")
            .isActive(true)
            .inn("6321322525")
            .ogrn("1136320021512")
            .build();

//    public static Client client = Client.builder()
//            .nameClient("ООО ИнструментТекстиль")
//            .fullNameClient("Общество с ограниченной ответственностью ИнструментТекстиль")
//            .inn("6321323773")
//            .ogrn("11363200L")
//            .build();


    public static ClientSearchResponseDto createEmptyResponseDto() {
        return ClientSearchResponseDto.builder()
                .clients(null)
                .build();
    }

    public static List<FormOwnershipDto> createFormOwnershipDtoList() {
        return List.of(
                new FormOwnershipDto("b2b145c9-95d6-4dbc-938c-1f4fea2f5922",
                        "Общество с ограниченной ответственностью", "ООО"),
                new FormOwnershipDto("e6c88dac-7b91-4f21-87ea-a55b3bee15f3",
                        "Индивидуальный предприниматель", "ИП"),
                new FormOwnershipDto("6d35eac8-a289-44df-b1c1-4cbd65687bd8",
                        "Акционерное общество", "АО")
        );
    }

    public static List<FormOwnership> createFormOwnershipList() {
        return List.of(
                new FormOwnership(UUID.randomUUID(),
                        "Общество с ограниченной ответственностью", "ООО"),
                new FormOwnership(UUID.randomUUID(),
                        "Индивидуальный предприниматель", "ИП"),
                new FormOwnership(UUID.randomUUID(),
                        "Акционерное общество", "АО")
        );
    }

}
