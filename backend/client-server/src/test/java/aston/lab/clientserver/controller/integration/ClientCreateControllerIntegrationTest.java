package aston.lab.clientserver.controller.integration;

import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
public class ClientCreateControllerIntegrationTest {

    public static final String USER = "test_user";
    public static final String ROLE = "ADMIN";
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private ClientRequestDto clientRequestDto;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void setup() {
        clientRequestDto = ClientRequestDto.builder()
                .nameClient("ООО ТестИнтеграция")
                .fullNameClient("ООО ТестИнтеграция")
                .addressLegal("г. Махачкала, ул. Разработчиков, д. 0x9B87AC")
                .inn("1234567890")
                .ogrn("1234567890123")
                .telNumber(List.of("+71234567890"))
                .revenue(BigDecimal.TEN)
                .curAccId("12345678901234567890")
                .formOwnershipId("e6c88dac-7b91-4f21-87ea-a55b3bee15f3")
                .managerId(UUID.randomUUID().toString())
                .okvedId("42dff346-ad0b-4229-918a-cda49ce76196")
                .businessVolId("f1187fbc-19a9-4bfc-b314-dcfafadd053e")
                .clientRepresentativeId("3552eff9-6317-49b0-bd5f-5c4e8091a52b")
                .categoryId(UUID.randomUUID().toString())
                .build();

        jdbcTemplate.update(
                "INSERT INTO form_ownership (id, full_name, name) VALUES (?, ?, ?)",
                UUID.fromString("e6c88dac-7b91-4f21-87ea-a55b3bee15f3"),
                "Общество оседлых оленеводов",
                "ООО"
        );
        jdbcTemplate.update(
                "INSERT INTO okved (id, code, name) VALUES (?, ?, ?)",
                UUID.fromString("42dff346-ad0b-4229-918a-cda49ce76196"),
                "01.02.03",
                "Производство прикольных изделий"
        );
        jdbcTemplate.update(
                "INSERT INTO business_volume (id, category) VALUES (?, ?)",
                UUID.fromString("f1187fbc-19a9-4bfc-b314-dcfafadd053e"),
                "Ну очень большой бизнес"
        );
        jdbcTemplate.update(
                "INSERT INTO client_representative (id, email, full_name, job_title) VALUES (?, ?, ?, ?)",
                UUID.fromString("3552eff9-6317-49b0-bd5f-5c4e8091a52b"),
                "kuznec@mail.ru",
                "Кузнецов Кузнец Кузнецович",
                "Кузнец"
        );
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("INSERT INTO category (id) VALUES (?)");
            ps.setObject(1, clientRequestDto.getCategoryId(), java.sql.Types.OTHER);
            return ps;
        });
    }

    @AfterEach
    void cleanup() {
        jdbcTemplate.execute("""
                TRUNCATE business_volume CASCADE;
                TRUNCATE form_ownership CASCADE;
                TRUNCATE okved CASCADE;
                TRUNCATE client_representative CASCADE;
                TRUNCATE tel_number CASCADE;
                TRUNCATE client CASCADE;
                """);
    }

    @Test
    @DisplayName("Интеграционный тест: успешное создание клиента")
    void whenCreateNewClient_thenSuccess() throws Exception {
        String json = mockMvc.perform(post("/api/client/v1.0/clients")
                        .with(user(USER).roles(ROLE))
                        .header("X-User-Id", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientRequestDto)))
                .andExpect(status().isCreated())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

        ClientResponseDto response = objectMapper.readValue(json, ClientResponseDto.class);
        assertThat(response.getMessage()).isEqualTo("Клиент успешно создан");
        assertThat(response.getClientId()).isNotNull();
        assertThat(response.getInn()).isEqualTo(clientRequestDto.getInn());
        assertThat(response.getOgrn()).isEqualTo(clientRequestDto.getOgrn());
        assertThat(response.getNameClient()).isEqualTo(clientRequestDto.getNameClient());
        assertThat(response.getFullNameClient()).isEqualTo(clientRequestDto.getFullNameClient());
        assertThat(response.getAddressLegal()).isEqualTo(clientRequestDto.getAddressLegal());
        assertThat(response.getCurAccId()).isEqualTo(clientRequestDto.getCurAccId());
        assertThat(response.getRevenue()).isEqualTo(clientRequestDto.getRevenue());
        assertThat(response.getTelNumber()).isEqualTo(clientRequestDto.getTelNumber());
        assertThat(response.getOkvedId().toString()).isEqualTo(clientRequestDto.getOkvedId());
        assertThat(response.getClientRepresentativeId().toString()).isEqualTo(clientRequestDto.getClientRepresentativeId());
        assertThat(response.getBusinessVolId().toString()).isEqualTo(clientRequestDto.getBusinessVolId());
        assertThat(response.getFormOwnershipId().toString()).isEqualTo(clientRequestDto.getFormOwnershipId());
        assertThat(response.getManagerId().toString()).isEqualTo(clientRequestDto.getManagerId());
    }

    @Test
    @DisplayName("Интеграционный тест: попытка создания существующего клиента")
    void whenCreateExistingClient_thanBadRequest() throws Exception {
        String sql = """
                INSERT INTO client (
                                    id,
                                    employee_id,
                                    name_client,
                                    full_name_client,
                                    address_legal,
                                    inn,
                                    ogrn,
                                    revenue,
                                    cur_acc_id,
                                    form_ownership_id,
                                    okved_id,
                                    business_vol_id,
                                    client_representative_id,
                                    manager_id,
                                    category_id
                                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(
                sql,
                UUID.randomUUID(),
                UUID.randomUUID(),
                clientRequestDto.getNameClient(),
                clientRequestDto.getFullNameClient(),
                clientRequestDto.getAddressLegal(),
                clientRequestDto.getInn(),
                clientRequestDto.getOgrn(),
                clientRequestDto.getRevenue(),
                clientRequestDto.getCurAccId(),
                UUID.fromString(clientRequestDto.getFormOwnershipId()),
                UUID.fromString(clientRequestDto.getOkvedId()),
                UUID.fromString(clientRequestDto.getBusinessVolId()),
                UUID.fromString(clientRequestDto.getClientRepresentativeId()),
                UUID.fromString(clientRequestDto.getManagerId()),
                UUID.fromString(clientRequestDto.getCategoryId()));

        mockMvc.perform(post("/api/client/v1.0/clients")
                        .with(user(USER).roles(ROLE))
                        .header("X-User-Id", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientRequestDto)))
                .andExpect(status().isBadRequest())
                .andDo(print());
    }

}
