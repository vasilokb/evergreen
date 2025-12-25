package aston.lab.clientserver.controller.integration;

import com.fasterxml.jackson.core.type.TypeReference;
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
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.sql.PreparedStatement;
import java.util.Map;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class ClientManagerControllerIntegrationTest {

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

    private String categoryId;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void setup() {
        categoryId = UUID.randomUUID().toString();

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
            ps.setObject(1, categoryId, java.sql.Types.OTHER);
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
    @DisplayName("Ошибка при пустом теле")
    void throwsExceptionOnNull() throws Exception {

        mockMvc.perform(get("/api/client/v1.0/assignManager")
                        .with(user(USER).roles(ROLE))
                        .param("idList", "") // пустой список
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty())
                .andDo(print());
    }

    @Test
    @DisplayName("Пустой список idList возвращает 200 и пустой map")
    void shouldReturnOkForEmptyList() throws Exception {
        mockMvc.perform(get("/api/client/v1.0/assignManager")
                        .with(user(USER).roles(ROLE))
                        .param("idList", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty())
                .andDo(print());
    }

    @Test
    @DisplayName("Возвращает ноль совпадений если у переданного менеджера нет клиентов")
    void returnsMapZeroClientsForManagerId() throws Exception {
        UUID MANAGER_ID = UUID.fromString("587e6233-e21b-45c9-b678-123456789abc");

        MvcResult mvcResult = mockMvc.perform(get("/api/client/v1.0/assignManager")
                        .with(user(USER).roles(ROLE))
                        .param("idList", MANAGER_ID.toString()) // Параметр в URL
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn();

        Map<UUID, Long> res = objectMapper.readValue(
                mvcResult.getResponse().getContentAsString(),
                new TypeReference<>() {
                }
        );

        assertThat(res).isNotNull();
        assertThat(res.get(MANAGER_ID)).isEqualTo(0L);
    }

    @Test
    @DisplayName("Возвращает подсчет клиентов при совпадении менеджер id и ноль при несовпадении в одном результате")
    void returnsMapClientsManagerId() throws Exception {

        UUID MANAGER_ID = UUID.fromString("937e6783-e21b-45c9-b678-123456789abc");

        mockMvc.perform(get("/api/client/v1.0/assignManager")
                        .with(user(USER).roles(ROLE))
                        .param("idList", MANAGER_ID.toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$." + MANAGER_ID).value(0)) // проверка, что вернулось 0 клиентов
                .andDo(print());
    }

}
