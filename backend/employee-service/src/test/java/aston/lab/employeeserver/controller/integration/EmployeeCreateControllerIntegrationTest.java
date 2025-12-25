package aston.lab.employeeserver.controller.integration;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.data.postgres.repository.PassportRepository;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.employeeserver.dto.response.AccountCreateResponseDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import aston.lab.employeeserver.filter.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeCreateControllerIntegrationTest {

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private AuthorizationClient authorizationClient;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("grand_capital_test")
            .withUsername("postgres")
            .withPassword("root");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private PassportRepository passportRepository;

    @BeforeEach
    void setUp() throws ServletException, IOException {
        mockJwtAuthenticationFilter();
        mockAuthorizationClient();
        createPositionIfNotExists();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Создание сотрудника — успешный ответ 201")
    void createEmployee_Returns201() throws Exception {
        CreateEmployeeRequestDto request = createRequestDto();

        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                "application/json",
                objectMapper.writeValueAsBytes(request)
        );

        MockMultipartFile photoPart = new MockMultipartFile(
                "photo",
                "photo.jpg",
                "image/jpeg",
                "dummy-photo-content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1.0/employees")
                        .file(userPart)
                        .file(photoPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Сотрудник успешно создан"))
                .andExpect(jsonPath("$.employeeId").exists());
    }

    private void mockJwtAuthenticationFilter() throws ServletException, IOException {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "ivan@example.ru", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
            SecurityContextHolder.getContext().setAuthentication(auth);

            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(ServletRequest.class), any(ServletResponse.class), any(FilterChain.class));
    }

    private void mockAuthorizationClient() {
        AccountCreateResponseDto mockAccountResponse = new AccountCreateResponseDto(UUID.randomUUID());
        when(authorizationClient.createEmployeeAccount(any(AccountResponseDto.class)))
                .thenReturn(mockAccountResponse);

        AccountDto mockAccountDto = AccountDto.builder()
                .accountId(UUID.randomUUID())
                .email("ivan@example.ru")
                .roleId(1L)
                .additionalRoles(List.of(2L, 3L))
                .status(AccountStatus.ACTIVE)
                .build();

        when(authorizationClient.getAccountsByIds(anyList()))
                .thenReturn(List.of(mockAccountDto));
    }

    private void createPositionIfNotExists() {
        UUID positionId = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
        if (positionRepository.findById(positionId).isEmpty()) {
            Position testPosition = Position.builder()
                    .id(positionId)
                    .name("Test Position")
                    .deleted(false)
                    .build();
            positionRepository.saveAndFlush(testPosition);
        }
    }

    private CreateEmployeeRequestDto createRequestDto() {
        return CreateEmployeeRequestDto.builder()
                .firstName("Иван")
                .middleName("Иванов")
                .lastName("Иванович")
                .birthday("1990-01-01")
                .startDate("2024-01-01")
                .positionId(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .managerId(UUID.fromString("e7c9de6e-472f-4ae4-8bb4-1fcb725d957b"))
                .email("ivan@example.ru")
                .phoneNumber("+71234567890")
                .series("1234")
                .numberPass("567890")
                .issuedBy("ОВД Центральный")
                .divisionCode("123-456")
                .registrationAddress("г. Москва")
                .passIssuedOn(LocalDate.of(2010, 1, 1))
                .mainRole(1L)
                .additionalRoles(List.of(2L, 3L))
                .accountId(UUID.fromString("c9588a32-b331-401c-9385-9757b8041c93"))
                .build();
    }

}
