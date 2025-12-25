package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.*;
import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class ClientMapperTest {

    private ClientMapper clientMapper;
    private ClientRequestMapper clientRequestMapper;
    private ClientResponseMapper clientResponseMapper;

    @BeforeEach
    void setUp() {
        clientMapper = Mappers.getMapper(ClientMapper.class);
        clientRequestMapper = Mappers.getMapper(ClientRequestMapper.class);
        clientResponseMapper = Mappers.getMapper(ClientResponseMapper.class);
    }

    @Test
    void clientRequestDtoToClient_shouldMapFields_andIgnoreTelNumbers() {
        String formOwnershipId = UUID.randomUUID().toString();
        String okvedId = UUID.randomUUID().toString();
        String businessVolId = UUID.randomUUID().toString();
        String representativeId = UUID.randomUUID().toString();
        String categoryId = UUID.randomUUID().toString();

        ClientRequestDto dto = ClientRequestDto.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .formOwnershipId(formOwnershipId)
                .okvedId(okvedId)
                .businessVolId(businessVolId)
                .clientRepresentativeId(representativeId)
                .categoryId(categoryId)
                .fullNameClient("Full")
                .nameClient("Short")
                .curAccId("12345678901234567890")
                .addressLegal("Addr")
                .telNumber(List.of("+79876543210"))
                .build();

        Client client = clientRequestMapper.clientRequestDtoToClient(dto);

        assertThat(client.getInn()).isEqualTo(dto.getInn());
        assertThat(client.getOgrn()).isEqualTo(dto.getOgrn());
        assertThat(client.getFullNameClient()).isEqualTo(dto.getFullNameClient());
        assertThat(client.getNameClient()).isEqualTo(dto.getNameClient());
        assertThat(client.getCurAccId()).isEqualTo(dto.getCurAccId());
        assertThat(client.getAddressLegal()).isEqualTo(dto.getAddressLegal());
        assertThat(client.getRevenue()).isEqualTo(dto.getRevenue());

        assertThat(client.getTelNumbers()).isNotNull();
        assertThat(client.getTelNumbers()).isEmpty();
    }

    @Test
    void toEntity_and_clientToClientResponseDto_roundtrip_andTelNumbersMapping() {
        String formOwnershipId = UUID.randomUUID().toString();
        String okvedId = UUID.randomUUID().toString();
        String businessVolId = UUID.randomUUID().toString();
        String representativeId = UUID.randomUUID().toString();
        String categoryId = UUID.randomUUID().toString();

        ClientRequestDto dto = ClientRequestDto.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .formOwnershipId(formOwnershipId)
                .okvedId(okvedId)
                .businessVolId(businessVolId)
                .clientRepresentativeId(representativeId)
                .categoryId(categoryId)
                .fullNameClient("ИнструментТекстиль")
                .nameClient("ООО ИТекстиль")
                .curAccId("12345678901234567890")
                .addressLegal("Самара")
                .telNumber(List.of("+79876543210"))
                .managerId(UUID.randomUUID().toString())
                .revenue(new BigDecimal("77.03"))
                .build();

        Client client = clientRequestMapper.toEntity(dto);

        assertThat(client.getFormOwnershipId()).isNotNull();
        assertThat(client.getFormOwnershipId().getId().toString()).isEqualTo(formOwnershipId);
        assertThat(client.getOkvedId().getId().toString()).isEqualTo(okvedId);
        assertThat(client.getBusinessVolId().getId().toString()).isEqualTo(businessVolId);
        assertThat(client.getClientRepresentativeId().getId().toString()).isEqualTo(representativeId);
        assertThat(client.getCategory().getId().toString()).isEqualTo(categoryId);

        assertThat(client.getTelNumbers()).isNotNull();

        TelNumber t = TelNumber.builder().number("+79876543210").build();
        client.setTelNumbers(List.of(t));
        client.setFormOwnershipId(FormOwnership.builder().id(UUID.fromString(formOwnershipId)).build());
        client.setOkvedId(Okved.builder().id(UUID.fromString(okvedId)).build());
        client.setBusinessVolId(BusinessVolume.builder().id(UUID.fromString(businessVolId)).build());
        client.setClientRepresentativeId(ClientRepresentative.builder().id(UUID.fromString(representativeId)).build());
        client.setCategory(Category.builder().id(UUID.fromString(categoryId)).build());

        ClientResponseDto response = clientResponseMapper.clientToClientResponseDto(client);

        assertThat(response).isNotNull();
        assertThat(response.getInn()).isEqualTo(client.getInn());
        assertThat(response.getFormOwnershipId()).isEqualTo(UUID.fromString(formOwnershipId));
        assertThat(response.getOkvedId()).isEqualTo(UUID.fromString(okvedId));
        assertThat(response.getBusinessVolId()).isEqualTo(UUID.fromString(businessVolId));
        assertThat(response.getClientRepresentativeId()).isEqualTo(UUID.fromString(representativeId));
        assertThat(response.getCategoryId()).isEqualTo(UUID.fromString(categoryId));
        assertThat(response.getTelNumber()).containsExactly("+79876543210");
    }

    @Test
    void updateClientFromDto_shouldUpdateOnlyMappedFields_andNotOverrideId_orTelNumbers() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .fullNameClient("Old Full")
                .addressLegal("Old Addr")
                .telNumbers(List.of(TelNumber.builder().number("+70000000000").build()))
                .build();

        String newFormOwnership = UUID.randomUUID().toString();
        ClientRequestDto updateDto = ClientRequestDto.builder()
                .fullNameClient("New Full")
                .addressLegal("New Addr")
                .formOwnershipId(newFormOwnership)
                .telNumber(List.of("+79999999999"))
                .build();

        clientRequestMapper.updateClientFromDto(updateDto, client);

        assertThat(client.getId()).isNotNull();
        assertThat(client.getFullNameClient()).isEqualTo("New Full");
        assertThat(client.getAddressLegal()).isEqualTo("New Addr");
        assertThat(client.getTelNumbers()).hasSize(1)
                .extracting(TelNumber::getNumber).containsExactly("+70000000000");
    }

    @Test
    void clientFindByInnAndOgrnResponseDto_shouldMapCorrectly_includingTelNumbers() {
        UUID formOwnershipId = UUID.randomUUID();
        UUID okvedId = UUID.randomUUID();
        UUID businessVolId = UUID.randomUUID();
        UUID representativeId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();

        Client client = Client.builder()
                .fullNameClient("Full")
                .inn("6321323773")
                .ogrn("1136320021200")
                .nameClient("Short")
                .formOwnershipId(FormOwnership.builder().id(formOwnershipId).build())
                .okvedId(Okved.builder().id(okvedId).build())
                .businessVolId(BusinessVolume.builder().id(businessVolId).build())
                .clientRepresentativeId(ClientRepresentative.builder().id(representativeId).build())
                .addressLegal("Addr")
                .revenue(new BigDecimal("77.03"))
                .curAccId("12345678901234567890")
                .managerId(managerId)
                .telNumbers(List.of(
                        TelNumber.builder().number("+71234567890").build(),
                        TelNumber.builder().number("+79876543210").build()
                ))
                .isActive(true)
                .build();

        ClientFindByInnAndOgrnResponseDto dto = clientResponseMapper.clientFindByInnAndOgrnResponseDto(client);

        assertThat(dto).isNotNull();
        assertThat(dto.getFullNameClient()).isEqualTo(client.getFullNameClient());
        assertThat(dto.getInn()).isEqualTo(client.getInn());
        assertThat(dto.getOgrn()).isEqualTo(client.getOgrn());
        assertThat(dto.getFormOwnershipId()).isEqualTo(formOwnershipId);
        assertThat(dto.getOkvedId()).isEqualTo(okvedId);
        assertThat(dto.getBusinessVolId()).isEqualTo(businessVolId);
        assertThat(dto.getClientRepresentativeId()).isEqualTo(representativeId);
        assertThat(dto.getCurAccId()).isEqualTo(client.getCurAccId());
        assertThat(dto.getManagerId()).isEqualTo(managerId);
        assertThat(dto.getTelNumber()).containsExactly("+71234567890", "+79876543210");
        assertThat(dto.getIsActive()).isTrue();
    }

    @Test
    void clientRepresentativeToDto_shouldMapSimpleFields() {
        UUID id = UUID.randomUUID();
        ClientRepresentative rep = ClientRepresentative.builder()
                .id(id)
                .fullName("Ivanov Ivan")
                .jobTitle("Director")
                .email("ivanov@example.com")
                .build();

        ClientRepresentativeDto dto = clientMapper.clientRepresentativeToDto(rep);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getFullName()).isEqualTo("Ivanov Ivan");
        assertThat(dto.getJobTitle()).isEqualTo("Director");
        assertThat(dto.getEmail()).isEqualTo("ivanov@example.com");
    }

    @Test
    void clientToClientPageResponseDto_and_toClientItem_and_toClientSearchResponseDto_shouldMap() {
        UUID id = UUID.randomUUID();
        Client client = Client.builder()
                .id(id)
                .inn("6321323773")
                .ogrn("1136320021200")
                .nameClient("ООО ИТекстиль")
                .fullNameClient("ИнструментТекстиль")
                .isActive(true)
                .build();

        ClientPageResponseDto pageDto = clientResponseMapper.clientToClientPageResponseDto(client);
        assertThat(pageDto).isNotNull();
        assertThat(pageDto.getClientId()).isEqualTo(id);
        assertThat(pageDto.getInn()).isEqualTo(client.getInn());
        assertThat(pageDto.getOgrn()).isEqualTo(client.getOgrn());
        assertThat(pageDto.getNameClient()).isEqualTo(client.getNameClient());
        assertThat(pageDto.getIsActive()).isEqualTo(client.getIsActive());

        ClientItem item = clientResponseMapper.toClientItem(client);
        assertThat(item).isNotNull();
        assertThat(item.getClientName()).isEqualTo(client.getFullNameClient());
        assertThat(item.getInn()).isEqualTo(client.getInn());
        assertThat(item.getOgrn()).isEqualTo(client.getOgrn());
        assertThat(item.getIsActive()).isEqualTo(client.getIsActive());

        ClientSearchResponseDto searchDto = clientResponseMapper.toClientSearchResponseDto(List.of(client));
        assertThat(searchDto).isNotNull();
        assertThat(searchDto.getClients()).hasSize(1);
        assertThat(searchDto.getClients().get(0).getClientName()).isEqualTo(client.getFullNameClient());
    }

    @Test
    void clientFindByIdDto_and_pageClientToClientPagedResponseDto_shouldMap_meta_and_list() {
        UUID formOwnershipId = UUID.randomUUID();
        UUID okvedId = UUID.randomUUID();
        UUID businessVolId = UUID.randomUUID();
        UUID representativeId = UUID.randomUUID();

        Client client = Client.builder()
                .inn("6321323773")
                .ogrn("1136320021200")
                .fullNameClient("Full")
                .nameClient("Short")
                .formOwnershipId(FormOwnership.builder().id(formOwnershipId).build())
                .okvedId(Okved.builder().id(okvedId).build())
                .businessVolId(BusinessVolume.builder().id(businessVolId).build())
                .clientRepresentativeId(ClientRepresentative.builder().id(representativeId).build())
                .telNumbers(List.of(TelNumber.builder().number("+71234567890").build()))
                .curAccId("12345678901234567890")
                .isActive(false)
                .build();

        ClientFindByIdDto findByIdDto = clientResponseMapper.clientFindByIdDto(client);
        assertThat(findByIdDto).isNotNull();
        assertThat(findByIdDto.getInn()).isEqualTo(client.getInn());
        assertThat(findByIdDto.getOgrn()).isEqualTo(client.getOgrn());
        assertThat(findByIdDto.getFormOwnership()).isEqualTo(formOwnershipId.toString());
        assertThat(findByIdDto.getOkved()).isEqualTo(okvedId.toString());
        assertThat(findByIdDto.getBusinessVol()).isEqualTo(businessVolId.toString());
        assertThat(findByIdDto.getClientRepresentative()).isEqualTo(representativeId.toString());
        assertThat(findByIdDto.getTelNumber()).containsExactly("+71234567890");
        assertThat(findByIdDto.getCurAccId()).isEqualTo(client.getCurAccId());
        assertThat(findByIdDto.getIsActive()).isFalse();


        Page<Client> page = new PageImpl<>(List.of(client), PageRequest.of(0, 10), 1);
        ClientPagedResponseDto paged = clientMapper.pageClientToClientPagedResponseDto(page);

        assertThat(paged).isNotNull();

        assertThat(paged.getTotalItems()).hasSize(1);
        ClientPageResponseDto first = paged.getTotalItems().get(0);
        assertThat(first.getInn()).isEqualTo(client.getInn());

        Meta meta = paged.getMeta();
        assertThat(meta).isNotNull();
        assertThat(meta.getPage()).isEqualTo(page.getNumber() + 1);
        assertThat(meta.getTotalPages()).isEqualTo(page.getTotalPages());
        assertThat(meta.getSortClientName()).isEqualTo("ASC");
    }

}
