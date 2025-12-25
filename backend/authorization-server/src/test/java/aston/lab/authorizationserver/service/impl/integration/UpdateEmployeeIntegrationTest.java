package aston.lab.authorizationserver.service.impl.integration;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.constant.AccountType;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.AccountRoleRepository;
import aston.lab.authorizationserver.data.repository.EmployeePhotoRepository;
import aston.lab.authorizationserver.data.repository.EmployeeRepository;
import aston.lab.authorizationserver.data.repository.PositionRepository;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.generator.PasswordGenerator;
import aston.lab.authorizationserver.mapper.EmployeeMapper;
import aston.lab.authorizationserver.mapper.NotificationMapper;
import aston.lab.authorizationserver.mapper.PositionMapper;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.service.EmployeeService;
import aston.lab.authorizationserver.service.RevokedTokenService;
import aston.lab.authorizationserver.service.TokenService;
import aston.lab.authorizationserver.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
@Import({EmployeeServiceImpl.class, UpdateEmployeeIntegrationTest.MapperTestConfig.class})
@ExtendWith(SpringExtension.class)
public class UpdateEmployeeIntegrationTest {

    private static final UUID ADMIN_ID = UUID.fromString("987e6543-e21b-45c9-b678-123456789abc");

    @TestConfiguration
    public static class MapperTestConfig {
        @Bean
        public NotificationMapper notificationMapper() {
            return Mappers.getMapper(NotificationMapper.class);
        }

        @Bean
        public EmployeeMapper employeeMapper() {
            return Mappers.getMapper(EmployeeMapper.class);
        }
    }

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PositionRepository positionRepository;
    @Autowired
    private AccountRepository accountRepository;
    @MockitoBean
    private PositionMapper positionMapper;
    @MockitoBean
    private PasswordGenerator passwordGenerator;
    @MockitoBean
    private HashPasswordGenerator hashPasswordGenerator;
    @MockitoBean
    private NotificationSender notificationSender;
    @MockitoBean
    private NotificationMessageFactory notificationMessageFactory;
    @MockitoBean
    private EmployeePhotoRepository employeePhotoRepository;
    @MockitoBean
    private AccountRoleRepository accountRoleRepository;
    @MockitoBean
    private RevokedTokenService revokedTokenService;
    @MockitoBean
    private AuthSourceService authSourceService;
    @MockitoBean
    private TokenService tokenService;
    @Autowired
    private EmployeeService employeeService;

    private UUID id;
    private Map<String, Position> positions = new HashMap<>();

    @BeforeEach
    void setUp() {
        Position testPosition1 = Position.builder().name("Test Position1").deleted(false).build();
        Position testPosition2 = Position.builder().name("Test Position2").deleted(false).build();
        positionRepository.save(testPosition1);
        positions.put("initial", testPosition1);
        positionRepository.save(testPosition2);
        positions.put("updated", testPosition2);

        Role admin = Role.builder()
                .name("admin")
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        Role test1 = Role.builder()
                .name("test1")
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        Role test2 = Role.builder()
                .name("test2")
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        roleRepository.save(admin);
        roleRepository.save(test1);
        roleRepository.save(test2);

        Account testAccount = Account.builder()
                .login("test@test.com")
                .password("test")
                .status(AccountStatus.ACTIVE)
                .type(AccountType.EMPLOYEE)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        accountRepository.save(testAccount);

        var ar1 = AccountRole.builder()
                .id(new AccountRoleId(testAccount.getId(), admin.getRoleId()))
                .role(admin)
                .account(testAccount)
                .isDefault(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .updatedBy(id)
                .isDeleted(false)
                .build();
        var ar2 = AccountRole.builder()
                .id(new AccountRoleId(testAccount.getId(), test1.getRoleId()))
                .role(test1)
                .account(testAccount)
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .updatedBy(id)
                .isDeleted(false)
                .build();
        var ar3 = AccountRole.builder()
                .id(new AccountRoleId(testAccount.getId(), test2.getRoleId()))
                .role(test2)
                .account(testAccount)
                .isDefault(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .updatedBy(id)
                .isDeleted(false)
                .build();
        accountRoleRepository.save(ar1);
        accountRoleRepository.save(ar2);
        accountRoleRepository.save(ar3);

        testAccount.setAccountRoles(new HashSet<>(Set.of(ar3)));

        Employee testEmployee = Employee.builder()
                .account(testAccount)
                .position(testPosition1)
                .firstName("first")
                .lastName("last")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2000, 1, 1))
                .number("79998886655")
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())

                .build();
        Employee save = employeeRepository.save(testEmployee);
        id = save.getId();

    }

    @Test
    @DisplayName("Обновление ok")
    void pass() {

        String admin = roleRepository.findByName("admin").get().getName();
        String test1 = roleRepository.findByName("test1").get().getName();
        String test2 = roleRepository.findByName("test2").get().getName();
        MultipartFile photo = Mockito.mock(MultipartFile.class);
        Set<String> roles = new HashSet<>(Set.of(admin, test1, test2));
        EmployeeUpdateByAdminDto.PersonalData personalData = EmployeeUpdateByAdminDto.PersonalData.builder()
                .firstName("updatedFirstName")
                .lastName("updatedLastName")
                .number("71112223344")
                .birthday(LocalDate.of(1991, 2, 2))
                .startDate(LocalDate.of(2001, 2, 2))
                .endDate(null)
                .positionId(positions.get("updated").getId())
                .isDeleted(false).build();

        EmployeeUpdateByAdminDto.RoleData roleData = EmployeeUpdateByAdminDto.RoleData.builder()
                .mainRole("admin").additionalRoles(Set.of("test1", "test2"))
                .email("new@new.com").build();

        EmployeeUpdateByAdminDto dto = EmployeeUpdateByAdminDto.builder().personalData(personalData).roleData(roleData).build();

        employeeService.updateEmployee(id, dto, photo, ADMIN_ID);

        Employee employee = employeeRepository.findById(id).get();
        assertEquals(personalData.getFirstName(), employee.getFirstName());
        assertEquals(personalData.getMiddleName(), employee.getMiddleName());
        assertEquals(personalData.getLastName(), employee.getLastName());
        assertEquals(personalData.getBirthday(), employee.getBirthday());
        assertEquals(personalData.getPositionId(), employee.getPosition().getId());
        assertEquals(personalData.getIsDeleted(), employee.isDeleted());
        assertEquals(personalData.getNumber(), employee.getNumber());
        assertEquals(personalData.getStartDate(), employee.getStartDate());
        assertEquals(personalData.getEndDate(), employee.getEndDate());
        Account account = employee.getAccount();
        assertEquals(roleData.getEmail(), account.getLogin());
        Set<AccountRole> accountRoles = account.getAccountRoles();
        boolean stringStream = accountRoles.stream()
                .map(AccountRole::getRole)
                .map(Role::getName)
                .allMatch(roles::contains);
        assertTrue(stringStream);
    }

}
