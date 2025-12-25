package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.model.EmployeePhoto;
import aston.lab.authorizationserver.data.model.Passport;
import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.EmployeePhotoRepository;
import aston.lab.authorizationserver.data.repository.EmployeeRepository;
import aston.lab.authorizationserver.data.repository.PositionRepository;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.dto.response.CreateEmployeeResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeResponseDto;
import aston.lab.authorizationserver.exception.AccountAccessDeniedException;
import aston.lab.authorizationserver.exception.ConflictException;
import aston.lab.authorizationserver.exception.EmployeeNotFoundException;
import aston.lab.authorizationserver.exception.RoleNotFoundException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.filter.JwtAuthentication;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.generator.PasswordGenerator;
import aston.lab.authorizationserver.mapper.EmployeeMapper;
import aston.lab.authorizationserver.mapper.NotificationMapper;
import aston.lab.authorizationserver.notification.NotificationMessage;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.notification.message.envelope.payload.UserRegistrationSuccessPayload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    private static final UUID ADMIN_ID = UUID.fromString("987e6543-e21b-45c9-b678-123456789abc");
    private final String LOGIN_OF_THE_EMPLOYEE = "lenov@example.ru";
    private final String EMPLOYEE_ID_STRING = "123e4567-e89b-12d3-a456-426614174000";

    @Mock
    private EmployeeMapper employeeMapper;
    @Mock
    private NotificationMapper notificationMapper;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PositionRepository positionRepository;
    @Mock
    private EmployeePhotoRepository employeePhotoRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private PasswordGenerator passwordGenerator;
    @Mock
    private HashPasswordGenerator hashPasswordGenerator;
    @Mock
    private NotificationSender notificationSender;
    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private CreateEmployeeRequestDto requestDto;
    private final UUID positionId = UUID.randomUUID();
    private final Long mainRoleId = 1L;
    private final UUID managerId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        requestDto = CreateEmployeeRequestDto.builder()
                .firstName("Иван")
                .middleName("Иванович")
                .lastName("Иванов")
                .birthday("1990-01-01")
                .startDate("2020-01-01")
                .email("ivanov@example.com")
                .phoneNumber("+79990001122")
                .positionId(positionId)
                .mainRole(mainRoleId)
                .managerId(managerId)
                .series("1234")
                .numberPass("567890")
                .issuedBy("УФМС")
                .divisionCode("770-001")
                .registrationAddress("г. Москва")
                .createPass(LocalDate.parse("2010-01-01"))
                .additionalRoles(Collections.emptyList())
                .build();
    }

    private Position createTestPosition() {
        return Position.builder()
                .id(positionId)
                .name("Разработчик")
                .build();
    }

    private Role createTestMainRole() {
        return Role.builder()
                .roleId(mainRoleId)
                .name("ROLE_DEVELOPER")
                .build();
    }

    private Employee createTestManager() {
        return Employee.builder()
                .id(managerId)
                .firstName("Петр")
                .lastName("Петров")
                .build();
    }

    @Test
    void getEmployeeProfile_Success() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setFirstName("John");
        employee.setLastName("Doe");

        EmployeeProfileResponseDto expectedResponse = EmployeeProfileResponseDto.builder()
                .employeeId(employeeId)
                .firstName("John")
                .lastName("Doe")
                .build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(employeeMapper.toEmployeeProfileResponse(employee)).thenReturn(expectedResponse);

        EmployeeProfileResponseDto actualResponse = employeeService.getEmployeeProfile(employeeId);

        assertEquals(expectedResponse, actualResponse);
        verify(employeeRepository, times(1)).findById(employeeId);
        verify(employeeMapper, times(1)).toEmployeeProfileResponse(employee);
    }

    @Test
    void getEmployeeProfile_NotFoundException() {
        UUID employeeId = UUID.randomUUID();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeProfile(employeeId));

        verify(employeeRepository, times(1)).findById(employeeId);
        verify(employeeMapper, never()).toEmployeeProfileResponse(any());
    }

    @Test
    @WithMockUser
    void createEmployee_Success() {
        Account account = new Account();
        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());
        Passport passport = new Passport();

        when(employeeRepository.existsByAccount_Login(requestDto.getEmail())).thenReturn(false);
        when(positionRepository.findById(positionId)).thenReturn(Optional.of(createTestPosition()));
        when(roleRepository.findById(mainRoleId)).thenReturn(Optional.of(createTestMainRole()));
        when(employeeRepository.findById(managerId)).thenReturn(Optional.of(createTestManager()));
        when(passwordGenerator.generate()).thenReturn("generatedPassword");
        when(employeeMapper.toAccount(requestDto)).thenReturn(account);
        when(employeeMapper.toEmployeeResponse(requestDto, account, createTestPosition(), createTestManager()))
                .thenReturn(employee);
        when(employeeMapper.toPassport(requestDto, employee)).thenReturn(passport);
        when(accountRepository.save(account)).thenReturn(account);
        when(employeeRepository.save(employee)).thenReturn(employee);

        CreateEmployeeResponseDto createEmployeeResponseDto = employeeService.createEmployee(requestDto,
                null, ADMIN_ID);

        assertNotNull(createEmployeeResponseDto);
        assertEquals(employee.getId(), createEmployeeResponseDto.id());
        verify(employeeRepository).existsByAccount_Login(requestDto.getEmail());
        verify(positionRepository).findById(positionId);
        verify(roleRepository).findById(mainRoleId);
        verify(employeeRepository).findById(managerId);
        verify(passwordGenerator).generate();
        verify(employeeMapper).toAccount(requestDto);
        verify(employeeMapper).toEmployeeResponse(requestDto, account, createTestPosition(), createTestManager());
        verify(employeeMapper).toPassport(requestDto, employee);
        verify(accountRepository).save(account);
        verify(employeeRepository).save(employee);
    }

    @Test
    @WithMockUser
    void createEmployee_EmailExists_ThrowsConflictException() {
        when(employeeRepository.existsByAccount_Login(requestDto.getEmail())).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> employeeService.createEmployee(requestDto, null, ADMIN_ID));
        assertEquals("Сотрудник с таким email уже существует", exception.getMessage());
        verify(employeeRepository).existsByAccount_Login(requestDto.getEmail());
        verify(positionRepository, never()).findById(any());
    }

    @Test
    @WithMockUser
    void createEmployee_PositionNotFound_ThrowsIllegalArgumentException() {
        when(employeeRepository.existsByAccount_Login(requestDto.getEmail())).thenReturn(false);
        when(positionRepository.findById(positionId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.createEmployee(requestDto, null, ADMIN_ID));
        assertEquals("Должность с таким id не найдена", exception.getMessage());
        verify(employeeRepository).existsByAccount_Login(requestDto.getEmail());
        verify(positionRepository).findById(positionId);
        verify(roleRepository, never()).findById(any());
    }

    @Test
    @WithMockUser
    void createEmployee_MainRoleNotFound_ThrowsIllegalArgumentException() {
        when(employeeRepository.existsByAccount_Login(requestDto.getEmail())).thenReturn(false);
        when(positionRepository.findById(positionId)).thenReturn(Optional.of(createTestPosition()));
        when(roleRepository.findById(mainRoleId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.createEmployee(requestDto, null, ADMIN_ID));
        assertEquals("Роль с таким id не найдена", exception.getMessage());
        verify(employeeRepository).existsByAccount_Login(requestDto.getEmail());
        verify(positionRepository).findById(positionId);
        verify(roleRepository).findById(mainRoleId);
        verify(employeeRepository, never()).findById(any());
    }

    @Test
    @WithMockUser
    void createEmployee_ManagerNotFound_ThrowsIllegalArgumentException() {
        when(employeeRepository.existsByAccount_Login(requestDto.getEmail())).thenReturn(false);
        when(positionRepository.findById(positionId)).thenReturn(Optional.of(createTestPosition()));
        when(roleRepository.findById(mainRoleId)).thenReturn(Optional.of(createTestMainRole()));
        when(employeeRepository.findById(managerId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.createEmployee(requestDto, null, ADMIN_ID));
        assertEquals("Менеджер с таким id не найден", exception.getMessage());
        verify(employeeRepository).existsByAccount_Login(requestDto.getEmail());
        verify(positionRepository).findById(positionId);
        verify(roleRepository).findById(mainRoleId);
        verify(employeeRepository).findById(managerId);
        verify(passwordGenerator, never()).generate();
    }

    @Test
    void getFilteredEmployees_WithRolesAndStatuses_ReturnsFilteredEmployees() {
        List<String> roles = Arrays.asList("ROLE_ADMIN", "ROLE_USER");
        List<String> statuses = Arrays.asList("ACTIVE", "INACTIVE");
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);

        Employee employee = createTestEmployeeWithRoleAndStatus("ROLE_ADMIN", "ACTIVE");
        Page<Employee> employeePage = new PageImpl<>(Collections.singletonList(employee), pageable, 1);

        EmployeeResponseDto responseDto = EmployeeResponseDto.builder()
                .employeeId(employee.getId())
                .mainRole("ROLE_ADMIN")
                .status("ACTIVE")
                .build();

        when(employeeRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(employeePage);
        when(employeeMapper.toEmployeeResponse(employee)).thenReturn(responseDto);

        Page<EmployeeResponseDto> result = employeeService.getFilteredEmployees(roles, statuses, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("ROLE_ADMIN", result.getContent().get(0).getMainRole());
        assertEquals("ACTIVE", result.getContent().get(0).getStatus());

        verify(employeeRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void getFilteredEmployees_WithOnlyRoles_ReturnsFilteredEmployees() {
        List<String> roles = List.of("ROLE_MANAGER");
        List<String> statuses = Collections.emptyList();
        int page = 0;
        int size = 5;
        Pageable pageable = PageRequest.of(page, size);

        Employee employee = createTestEmployeeWithRoleAndStatus("ROLE_MANAGER", "ACTIVE");
        Page<Employee> employeePage = new PageImpl<>(Collections.singletonList(employee), pageable, 1);

        EmployeeResponseDto responseDto = EmployeeResponseDto.builder()
                .employeeId(employee.getId())
                .mainRole("ROLE_MANAGER")
                .status("ACTIVE")
                .build();

        when(employeeRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(employeePage);
        when(employeeMapper.toEmployeeResponse(employee)).thenReturn(responseDto);

        Page<EmployeeResponseDto> result = employeeService.getFilteredEmployees(roles, statuses, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("ROLE_MANAGER", result.getContent().get(0).getMainRole());

        verify(employeeRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void getFilteredEmployees_WithNoFilters_ReturnsAllEmployees() {
        List<String> roles = Collections.emptyList();
        List<String> statuses = Collections.emptyList();
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);

        Employee employee = createTestEmployeeWithRoleAndStatus("ROLE_GUEST", "ACTIVE");
        Page<Employee> employeePage = new PageImpl<>(Collections.singletonList(employee), pageable, 1);

        EmployeeResponseDto responseDto = EmployeeResponseDto.builder()
                .employeeId(employee.getId())
                .mainRole("ROLE_GUEST")
                .status("ACTIVE")
                .build();

        when(employeeRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(employeePage);
        when(employeeMapper.toEmployeeResponse(employee)).thenReturn(responseDto);

        Page<EmployeeResponseDto> result = employeeService.getFilteredEmployees(roles, statuses, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(employeeRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    private Employee createTestEmployeeWithRoleAndStatus(String roleName, String status) {
        Role role = Role.builder()
                .roleId(1L)
                .name(roleName)
                .build();

        AccountRole accountRole = AccountRole.builder()
                .role(role)
                .isDefault(true)
                .build();

        Account account = Account.builder()
                .status(AccountStatus.valueOf(status))
                .accountRoles(Collections.singleton(accountRole))
                .build();

        return Employee.builder()
                .id(UUID.randomUUID())
                .account(account)
                .build();
    }

    @Nested
    @DisplayName("UpdateEmployee метод модульные тесты")
    public class UpdateEmployeeTests {

        private UUID id;

        private Employee model;

        private EmployeePhoto empPhoto;

        private EmployeeUpdateByAdminDto dto;

        private Set<String> allRolesFromDto;

        @BeforeEach
        void setUp() {
            id = UUID.randomUUID();

            model = Employee.builder()
                    .id(id)
                    .firstName("Name")
                    .lastName("Name")
                    .startDate(LocalDate.now())
                    .account(Account.builder().accountRoles(new HashSet<>(Set.of(
                                    AccountRole.builder()
                                            .role(Role.builder().roleId(1L).name("testRole").build())
                                            .isDefault(true)
                                            .build())))
                            .build())
                    .position(Position.builder().name("current").build())
                    .number("78889991122")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .isDeleted(false).build();

            EmployeeUpdateByAdminDto.PersonalData personalData = EmployeeUpdateByAdminDto.PersonalData.builder()
                    .firstName("updatedFirstName")
                    .lastName("updatedLastName")
                    .number("71112223344")
                    .birthday(LocalDate.of(1991, 2, 2))
                    .startDate(LocalDate.of(2001, 2, 2))
                    .endDate(null)
                    .positionId(UUID.randomUUID())
                    .isDeleted(false).build();

            EmployeeUpdateByAdminDto.RoleData roleData = EmployeeUpdateByAdminDto.RoleData.builder()
                    .mainRole("testRole3").additionalRoles(Set.of("testRole2", "testRole"))
                    .email("new@new.com").build();

            dto = EmployeeUpdateByAdminDto.builder().personalData(personalData).roleData(roleData).build();

            allRolesFromDto = new HashSet<>();
            allRolesFromDto.add("testRole3");
            allRolesFromDto.addAll(dto.getRoleData().getAdditionalRoles());

            empPhoto = EmployeePhoto.builder().id(UUID.randomUUID()).employee(model).build();

        }

        @Test
        @DisplayName("Исключение при проверке должности")
        public void trowIllegalArgumentOnCheckPosition() {
            MultipartFile photo = Mockito.mock(MultipartFile.class);
            var expected = "Некорректная должность. Выберите роль из списка";
            when(employeeRepository.findById(id)).thenReturn(Optional.of(model));
            doThrow(new IllegalArgumentException(expected)).when(positionRepository).findById(dto.getPersonalData()
                    .getPositionId());

            var result = assertThrows(IllegalArgumentException.class, () -> {
                employeeService.updateEmployee(id, dto, photo, ADMIN_ID);
            });

            assertEquals(expected, result.getMessage());
        }

        @Test
        @DisplayName("Исключение сотрудник не найден")
        public void trowEmployeeNotFoundOnEmployeeFindById() {
            MultipartFile photo = Mockito.mock(MultipartFile.class);
            var expected = "Сотрудник с таким ID не найден";

            doThrow(new EmployeeNotFoundException(expected)).when(employeeRepository).findById(any());

            var result = assertThrows(EmployeeNotFoundException.class, () -> {
                employeeService.updateEmployee(id, dto, photo, ADMIN_ID);
            });

            assertEquals(expected, result.getMessage());
        }

        @Test
        @DisplayName("Успешный кейс")
        public void pass() {
            MultipartFile photo = Mockito.mock(MultipartFile.class);
            Position position = Position.builder().build();
            Role role2 = Role.builder().roleId(2L).name("testRole2").build();
            List<Role> roles = List.of(Role.builder().roleId(1L).name("testRole").build(), role2);

            when(employeePhotoRepository.findByEmployee_Id(any())).thenReturn(Optional.of(empPhoto));
            when(roleRepository.findAllByNameIn(allRolesFromDto)).thenReturn(roles);
            when(employeeRepository.findById(id)).thenReturn(Optional.of(model));
            when(positionRepository.findById(dto.getPersonalData().getPositionId())).thenReturn(Optional.ofNullable(position));
            when(employeePhotoRepository.findByEmployee_Id(any(UUID.class))).thenReturn(Optional.empty());
            when(positionRepository.findById(dto.getPersonalData().getPositionId()))
                    .thenReturn(Optional.ofNullable(position));
            when(employeeRepository.save(any(Employee.class))).thenReturn(any(Employee.class));

            employeeService.updateEmployee(id, dto, photo, ADMIN_ID);

            verify(employeeRepository, times(1)).findById(any(UUID.class));
            verify(positionRepository, times(1)).findById(any(UUID.class));
            verify(employeeRepository, times(1)).save(any(Employee.class));
        }

        @Test
        @DisplayName("Исключение RoleNotFound если репозиторий ничего не вернул")
        public void throwRoleNotFoundExceptionOnRoleRepositoryReturnsEmpty() {

            Position position = Position.builder().build();
            MultipartFile photo = Mockito.mock(MultipartFile.class);
            var expected = "Roles not found";

            when(employeeRepository.findById(id)).thenReturn(Optional.of(model));
            when(positionRepository.findById(dto.getPersonalData().getPositionId())).thenReturn(Optional.of(position));
            when(roleRepository.findAllByNameIn(any())).thenReturn(new ArrayList<Role>());

            var result = assertThrows(RoleNotFoundException.class, () -> employeeService.updateEmployee(id, dto, photo, ADMIN_ID));

            assertEquals(expected, result.getMessage());

            verify(employeeRepository, times(1)).findById(any(UUID.class));
            verify(positionRepository, times(1)).findById(any(UUID.class));
        }

        @Test
        @DisplayName("Успешное создание нового AccountRole при отсутствии роли")
        public void passCreateNewAccountRoleWhenRoleNotExists() {
            Position position = Position.builder().build();
            MultipartFile photo = Mockito.mock(MultipartFile.class);
            Role role2 = Role.builder().roleId(2L).name("testRole2").build();
            List<Role> roles = List.of(Role.builder().roleId(1L).name("testRole").build(), role2);
            when(employeeRepository.findById(id)).thenReturn(Optional.of(model));
            when(positionRepository.findById(dto.getPersonalData().getPositionId())).thenReturn(Optional.of(position));
            when(roleRepository.findAllByNameIn(allRolesFromDto)).thenReturn(roles);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

            employeeService.updateEmployee(id, dto, photo, ADMIN_ID);

            verify(employeeRepository, times(1)).findById(any(UUID.class));
            verify(positionRepository, times(1)).findById(any(UUID.class));
            verify(employeeRepository, times(1)).save(any(Employee.class));

            Account updatedAccount = model.getAccount();
            AccountRole newRole = updatedAccount.getAccountRoles().stream()
                    .filter(r -> r.getRole().getRoleId() != null && r.getRole().getRoleId().equals(2L))
                    .findFirst()
                    .orElse(null);
            assertNotNull(newRole);
            assertEquals(model.getAccount().getId(), newRole.getId().getAccountId());
            assertEquals(2L, newRole.getRole().getRoleId());
            assertEquals(role2, newRole.getRole());
            assertFalse(newRole.isDefault());
            assertFalse(newRole.isDeleted());
            assertNotNull(newRole.getCreatedAt());
        }

        @Test
        @DisplayName("Успешное обновление существующего AccountRole")
        public void passUpdateExistingAccountRole() {
            Position position = Position.builder().build();
            MultipartFile photo = Mockito.mock(MultipartFile.class);
            Role role2 = Role.builder().roleId(2L).name("testRole2").build();
            List<Role> roles = List.of(Role.builder().roleId(1L).name("testRole").build(), role2);

            AccountRole existingRole = AccountRole.builder()
                    .id(new AccountRoleId(model.getAccount().getId(), 1L))
                    .account(model.getAccount())
                    .role(Role.builder().roleId(1L).name("testRole").build())
                    .isDefault(false)
                    .isDeleted(true)
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .build();
            model.getAccount().getAccountRoles().clear();
            model.getAccount().getAccountRoles().add(existingRole);

            when(employeeRepository.findById(id)).thenReturn(Optional.of(model));
            when(positionRepository.findById(dto.getPersonalData().getPositionId())).thenReturn(Optional.of(position));
            when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(roleRepository.findAllByNameIn(allRolesFromDto)).thenReturn(roles);

            employeeService.updateEmployee(id, dto, photo, ADMIN_ID);

            verify(employeeRepository, times(1)).findById(any(UUID.class));
            verify(positionRepository, times(1)).findById(any(UUID.class));
            verify(employeeRepository, times(1)).save(any(Employee.class));

            AccountRole updatedRole = model.getAccount().getAccountRoles().stream()
                    .filter(r -> r.getRole().getRoleId() != null && r.getRole().getRoleId().equals(1L))
                    .findFirst()
                    .orElse(null);
            assertNotNull(updatedRole);
            assertFalse(updatedRole.isDefault());
            assertFalse(updatedRole.isDeleted());
            assertNotNull(updatedRole.getCreatedAt());
        }

    }

    @Test
    @DisplayName("Пароль не должен совпадать с предыдущим")
    public void failPasswordMatchPrevious() {
        ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto =
                new ChangeEmployeePasswordByAdminRequestDto("password", "password");
        Employee employee = new Employee();
        employee.setAccount(Account.builder().password("password").build());
        UUID uuid = UUID.randomUUID();
        Mockito.when(employeeRepository.findById(uuid)).thenReturn(Optional.of(employee));

        assertThrows(IllegalArgumentException.class, () ->
                employeeService.changeEmployeePasswordByAdmin(uuid, changeEmployeePasswordByAdminRequestDto));
    }

    @Test
    @DisplayName("Успешное обновление данных сотрудника самим собой")
    void sendRequestForEmployeeUpdate_Success_AsSelf() {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        String login = "lenov@example.ru";

        Employee employee = createEmployeeWithLogin(employeeId, login);
        employee.setFirstName("OldName");

        UpdateEmployeeDataDto updateDto = new UpdateEmployeeDataDto();
        updateDto.setFirstName("AnyName");

        setupSecurityContext(EMPLOYEE_ID_STRING);

        NotificationMessage message = mock(NotificationMessage.class);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(notificationMessageFactory.createProfileUpdateMessage(login, employeeId, updateDto)).thenReturn(message);

        employeeService.sendRequestForEmployeeUpdate(employeeId, updateDto, null);

        verify(employeeRepository).findById(employeeId);
        verify(notificationMessageFactory).createProfileUpdateMessage(eq(login), eq(employeeId), eq(updateDto));
        verify(notificationSender).send(any(NotificationMessage.class));
    }


    @Test
    @DisplayName("Ошибка при попытке обновления пользователем данных другого сотрудника")
    void sendRequestForEmployeeUpdate_Fails_AsNonSelf() {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        String employeeLogin = "ivanov@example.ru";

        Employee employee = createEmployeeWithLogin(employeeId, employeeLogin);
        UpdateEmployeeDataDto updateDto = new UpdateEmployeeDataDto();
        setupSecurityContext("9da67855-96d1-410c-a8d2-ee63ca129355");

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        AccountAccessDeniedException exception = assertThrows(AccountAccessDeniedException.class, () ->
                employeeService.sendRequestForEmployeeUpdate(employeeId, updateDto, null)
        );

        assertEquals("Вы можете редактировать только свои данные", exception.getMessage());
        verify(employeeRepository).findById(employeeId);
        verify(notificationSender, never()).send(any());
    }

    @Test
    @DisplayName("Создание уведомления об успешной регистрации пользователя")
    void shouldCreateUserRegistrationSuccessPayload() {

        UUID employeeId = UUID.randomUUID();
        String password = "newStrongPassword";

        Employee employee = Employee.builder()
                .id(employeeId)
                .firstName("Иван")
                .lastName("Иванов")
                .account(Account.builder().login("ivanov@example.com").build())
                .build();

        UserRegistrationSuccessPayload expectedPayload = UserRegistrationSuccessPayload.builder()
                .id(employeeId)
                .firstName("Иван")
                .lastName("Иванов")
                .password(password)
                .build();

        when(notificationMapper.toUserRegistrationSuccessPayload(password, employee))
                .thenReturn(expectedPayload);

        UserRegistrationSuccessPayload payload =
                notificationMapper.toUserRegistrationSuccessPayload(password, employee);

        assertNotNull(payload);
        assertEquals(expectedPayload, payload);
        assertEquals(password, payload.getPassword());
        assertEquals("Иван", payload.getFirstName());

        verify(notificationMapper).toUserRegistrationSuccessPayload(password, employee);
    }

    @Test
    @DisplayName("Ошибка при попытке обновления данных несуществующего сотрудника")
    void sendRequestForEmployeeUpdate_Fails_EmployeeNotFound() {
        UUID employeeId = UUID.randomUUID();
        UpdateEmployeeDataDto updateDto = new UpdateEmployeeDataDto();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(EmployeeNotFoundException.class, () ->
                employeeService.sendRequestForEmployeeUpdate(employeeId, updateDto, null)
        );

        assertEquals("Сотрудник с таким ID не найден", exception.getMessage());
        verify(employeeRepository, times(1)).findById(employeeId);
        verify(notificationSender, never()).send(any());
    }

    @Test
    @DisplayName("Ошибка при попытке обновления пустыми данными")
    void sendRequestForEmployeeUpdate_ThrowsException_WhenDtoIsEmpty() {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        String login = "lenov@example.ru";

        Employee employee = createEmployeeWithLogin(employeeId, login);
        UpdateEmployeeDataDto emptyDto = new UpdateEmployeeDataDto();

        setupSecurityContext(EMPLOYEE_ID_STRING);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> employeeService.sendRequestForEmployeeUpdate(employeeId, emptyDto, null));

        assertEquals("Нет изменений для обновления", ex.getMessage());

        verify(employeeRepository).findById(employeeId);

        verifyNoInteractions(notificationMapper, notificationMessageFactory, notificationSender);
    }

    @Test
    @DisplayName("Обновление с null для некоторых полей и значениями для других")
    void sendRequestForEmployeeUpdate_Success_WithNullAndChangedFields() {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        String login = "lenov@example.ru";

        Employee employee = createEmployeeWithLogin(employeeId, login);

        UpdateEmployeeDataDto dto = new UpdateEmployeeDataDto();
        dto.setFirstName(null);
        dto.setEmail("newemail@example.com");

        NotificationMessage message = mock(NotificationMessage.class);

        setupSecurityContext(EMPLOYEE_ID_STRING);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(notificationMessageFactory.createProfileUpdateMessage(login, employeeId, dto)).thenReturn(message);

        employeeService.sendRequestForEmployeeUpdate(employeeId, dto, null);

        verify(employeeRepository).findById(employeeId);
        verify(notificationMessageFactory).createProfileUpdateMessage(login, employeeId, dto);
        verify(notificationSender).send(message);
    }

    @DisplayName("Обработка ситуации, когда сотрудник младше 14 лет")
    @Test
    void sendRequestForEmployeeUpdate_WithTodayAsBirthday_ShouldThrow() {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        String login = LOGIN_OF_THE_EMPLOYEE;

        Employee employee = createEmployeeWithLogin(employeeId, login);

        LocalDate birthday = LocalDate.now();
        UpdateEmployeeDataDto updateDto = new UpdateEmployeeDataDto();
        updateDto.setBirthday(birthday);

        setupSecurityContext(EMPLOYEE_ID_STRING);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        assertThrows(IllegalArgumentException.class, () -> {
            employeeService.sendRequestForEmployeeUpdate(employeeId, updateDto, null);
        });
    }

    private Employee createEmployeeWithLogin(UUID id, String login) {
        Employee employee = new Employee();
        employee.setId(id);
        Account account = new Account();
        account.setLogin(login);
        employee.setAccount(account);
        return employee;
    }

    private void setupSecurityContext(String sub) {
        Authentication authentication = new JwtAuthentication(null, sub, null);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

}
