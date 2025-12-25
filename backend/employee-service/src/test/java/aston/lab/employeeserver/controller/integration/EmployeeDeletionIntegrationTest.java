package aston.lab.employeeserver.controller.integration;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Disabled
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EmployeeDeletionIntegrationTest {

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
    private EmployeeRepository employeeRepository;

    @Autowired
    private PositionRepository positionRepository;

    private Employee testEmployee;

    @BeforeEach
    public void setup() {
        Position position = positionRepository.save(Position.builder()
                .name("Developer")
                .build());

        testEmployee = Employee.builder()
                .firstName("Иван")
                .lastName("Иванов")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2020, 1, 1))
                .phoneNumber("+79991234567")
                .position(position)
                .deleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accountId(UUID.randomUUID())
                .build();

        testEmployee = employeeRepository.save(testEmployee);
    }

    @Test
    public void testLogicalDeleteEmployee() throws Exception {

        LocalDate today = LocalDate.now();
        String json = String.format("""
                    {
                      "deleted": true,
                      "endDate": "%s"
                    }
                """, today);

        mockMvc.perform(patch("/api/v1.0/employees/" + testEmployee.getId() + "/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        Employee deletedEmployee = employeeRepository.findById(testEmployee.getId()).orElseThrow();
        Assertions.assertTrue(deletedEmployee.getDeleted());
    }

}