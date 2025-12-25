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
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.AccountCreateResponseDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import aston.lab.employeeserver.filter.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EmployeeUpdateControllerIntegrationTest {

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

    private UUID testEmployeeId;

    @BeforeEach
    void setUp() throws ServletException, IOException {
        mockJwtAuthenticationFilter();
        mockAuthorizationClient();
        createPositionIfNotExists();
        testEmployeeId = createTestEmployee().getId();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Обновление сотрудника — успешный ответ 200")
    void updateEmployee_Returns200() throws Exception {
        EmployeeUpdateRequestDto request = EmployeeUpdateRequestDto.builder()
                .personalData(EmployeeUpdateRequestDto.PersonalData.builder()
                        .firstName("Ванек")
                        .phoneNumber("79991234567")
                        .build())
                .roleData(EmployeeUpdateRequestDto.RoleData.builder()
                        .email("updated.ivan@example.ru")
                        .build())
                .build();

        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                "application/json",
                objectMapper.writeValueAsBytes(request)
        );

        MockMultipartFile photoPart = new MockMultipartFile(
                "photo",
                "updated-photo.jpg",
                "image/jpeg",
                "updated-photo-content".getBytes()
        );

        mockMvc.perform(multipart(PATCH, "/api/v1.0/employees/{id}", testEmployeeId)
                        .file(userPart)
                        .file(photoPart))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Данные сотрудника успешно обновлены"));

        Employee updatedEmployee = employeeRepository.findById(testEmployeeId).orElseThrow();
        Assertions.assertEquals("Ванек", updatedEmployee.getFirstName());
        Assertions.assertEquals("79991234567", updatedEmployee.getPhoneNumber());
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

        AccountDto mockUpdatedAccountDto = AccountDto.builder()
                .accountId(mockAccountDto.accountId())
                .email("updated@ivan.example.ru")
                .roleId(1L)
                .additionalRoles(List.of(2L, 3L))
                .status(AccountStatus.ACTIVE)
                .build();
        when(authorizationClient.updateEmployeeAccount(any(AccountResponseDto.class)))
                .thenReturn(mockUpdatedAccountDto);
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

    private Employee createTestEmployee() {
        UUID managerId = UUID.fromString("e7c9de6e-472f-4ae4-8bb4-1fcb725d957b");
        Employee manager = createRootManager(managerId);

        UUID accountId = UUID.fromString("c9588a32-b331-401c-9385-9757b8041c93");
        Employee tempEmployee = Employee.builder()
                .firstName("Иван")
                .middleName("Иванов")
                .lastName("Иванович")
                .birthday(LocalDate.parse("1990-01-01"))
                .startDate(LocalDate.parse("2024-01-01"))
                .createdAt(LocalDate.now().atStartOfDay())
                .updatedAt(LocalDate.now().atStartOfDay())
                .endDate(null)
                .phoneNumber("71234567890")
                .position(positionRepository.findById(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6")).orElseThrow())
                .manager(manager)
                .accountId(accountId)
                .deleted(false)
                .build();
        tempEmployee = employeeRepository.saveAndFlush(tempEmployee);

        Passport testPassport = createPassport(tempEmployee);
        tempEmployee.setPassport(testPassport);
        return employeeRepository.saveAndFlush(tempEmployee);
    }

    private Employee createRootManager(UUID managerId) {
        if (employeeRepository.findById(managerId).isEmpty()) {
            Employee tempManager = Employee.builder()
                    .id(managerId)
                    .firstName("Manager")
                    .lastName("Test")
                    .startDate(LocalDate.now().minusYears(5))
                    .createdAt(LocalDate.now().atStartOfDay())
                    .updatedAt(LocalDate.now().atStartOfDay())
                    .phoneNumber("+71234567890")
                    .position(positionRepository.findById(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6")).orElseThrow())
                    .accountId(UUID.randomUUID())
                    .deleted(false)
                    .manager(null)
                    .build();
            tempManager = employeeRepository.saveAndFlush(tempManager);

            Passport managerPassport = createPassport(tempManager);
            tempManager.setPassport(managerPassport);
            employeeRepository.saveAndFlush(tempManager);
        }
        return employeeRepository.findById(managerId).orElseThrow();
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
