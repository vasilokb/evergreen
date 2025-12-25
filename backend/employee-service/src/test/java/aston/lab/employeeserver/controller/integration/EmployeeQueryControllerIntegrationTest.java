package aston.lab.employeeserver.controller.integration;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Passport;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.data.postgres.repository.PassportRepository;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import aston.lab.employeeserver.dto.AccountDto;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EmployeeQueryControllerIntegrationTest {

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
        createTestEmployees();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        employeeRepository.deleteAll();
    }

    @Test
    @DisplayName("Query employees — базовый случай возвращает страницу с данными (200)")
    void queryEmployees_BasicCase_ReturnsPageWithData() throws Exception {
        mockMvc.perform(get("/api/v1.0/employees")
                        .param("lastName", "Иванов")
                        .param("sort", "lastName")
                        .param("page", "1")
                        .param("size", "20")
                        .param("role", "")
                        .param("status", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].firstName").value("Иван"));
    }

    @Test
    @DisplayName("Query employees — invalid page (0) возвращает 400")
    void queryEmployees_InvalidPage_Returns400() throws Exception {
        mockMvc.perform(get("/api/v1.0/employees")
                        .param("page", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Query employees — unsupported sort возвращает 400")
    void queryEmployees_UnsupportedSort_Returns400() throws Exception {
        mockMvc.perform(get("/api/v1.0/employees")
                        .param("sort", "invalidField"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Query employees — invalid size возвращает 400")
    void queryEmployees_InvalidSize_Returns400() throws Exception {
        mockMvc.perform(get("/api/v1.0/employees")
                        .param("size", "10"))
                .andExpect(status().isBadRequest());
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

    private void createTestEmployees() {
        Position position = positionRepository.findById(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6")).orElseThrow();
        UUID accountId = UUID.fromString("c9588a32-b331-401c-9385-9757b8041c93");

        Employee employee1 = Employee.builder()
                .firstName("Иван")
                .lastName("Иванов")
                .startDate(LocalDate.now())
                .createdAt(LocalDate.now().atStartOfDay())
                .updatedAt(LocalDate.now().atStartOfDay())
                .phoneNumber("+71234567890")
                .position(position)
                .accountId(accountId)
                .deleted(false)
                .build();
        employee1 = employeeRepository.saveAndFlush(employee1);
        Passport passport1 = createPassport(employee1);
        employee1.setPassport(passport1);
        employeeRepository.saveAndFlush(employee1);

        Employee employee2 = Employee.builder()
                .firstName("Петр")
                .lastName("Иванов")
                .startDate(LocalDate.now())
                .createdAt(LocalDate.now().atStartOfDay())
                .updatedAt(LocalDate.now().atStartOfDay())
                .phoneNumber("+71234567891")
                .position(position)
                .accountId(accountId)
                .deleted(false)
                .build();
        employee2 = employeeRepository.saveAndFlush(employee2);
        Passport passport2 = createPassport(employee2);
        employee2.setPassport(passport2);
        employeeRepository.saveAndFlush(employee2);

        Employee employee3 = Employee.builder()
                .firstName("Сергей")
                .lastName("Петров")
                .startDate(LocalDate.now())
                .createdAt(LocalDate.now().atStartOfDay())
                .updatedAt(LocalDate.now().atStartOfDay())
                .phoneNumber("+71234567892")
                .position(position)
                .accountId(accountId)
                .deleted(false)
                .build();
        employee3 = employeeRepository.saveAndFlush(employee3);
        Passport passport3 = createPassport(employee3);
        employee3.setPassport(passport3);
        employeeRepository.saveAndFlush(employee3);
    }

    private Passport createPassport(Employee employee) {
        Passport passport = Passport.builder()
                .series("1234")
                .number("567890")
                .issuedBy("ОВД Центральный")
                .divisionCode("123-456")
                .registrationAddress("г. Москва")
                .passIssuedOn(LocalDate.of(2010, 1, 1))
                .createdAt(LocalDate.now().atStartOfDay())
                .updatedAt(LocalDate.now().atStartOfDay())
                .deleted(false)
                .build();
        passport.setEmployee(employee);
        return passportRepository.saveAndFlush(passport);
    }

}
