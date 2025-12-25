package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.model.EmployeePhoto;
import aston.lab.authorizationserver.data.model.OldPassword;
import aston.lab.authorizationserver.data.model.Passport;
import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.AccountRoleRepository;
import aston.lab.authorizationserver.data.repository.EmployeePhotoRepository;
import aston.lab.authorizationserver.data.repository.EmployeeRepository;
import aston.lab.authorizationserver.data.repository.PositionRepository;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.data.repository.spec.EmployeeSpecifications;
import aston.lab.authorizationserver.dto.request.ChangeDefaultRoleRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeDeletionRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.dto.response.*;
import aston.lab.authorizationserver.exception.AccountAccessDeniedException;
import aston.lab.authorizationserver.exception.ConflictException;
import aston.lab.authorizationserver.exception.EmployeeNotFoundException;
import aston.lab.authorizationserver.exception.EmployeePhotoGetByteException;
import aston.lab.authorizationserver.exception.PasswordUsedEarlierException;
import aston.lab.authorizationserver.exception.RoleNotFoundException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.generator.PasswordGenerator;
import aston.lab.authorizationserver.mapper.EmployeeMapper;
import aston.lab.authorizationserver.notification.NotificationMessage;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.notification.message.envelope.payload.ProfileUpdatePayload;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.service.EmployeeService;
import aston.lab.authorizationserver.service.RevokedTokenService;
import aston.lab.authorizationserver.service.TokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final static String PHOTO_URI_TEMPLATE = "auth/v1.0/employees/{0}/photo";
    private final int OLD_PASSWORDS_CHECK_COUNT = 20;
    private final int AGE_OF_THE_EMPLOYEE = 14;

    private final EmployeeRepository employeeRepository;
    private final AccountRoleRepository accountRoleRepository;
    private final EmployeeMapper employeeMapper;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PositionRepository positionRepository;
    private final PasswordGenerator passwordGenerator;
    private final NotificationSender notificationSender;
    private final NotificationMessageFactory notificationMessageFactory;
    private final EmployeePhotoRepository employeePhotoRepository;
    private final RevokedTokenService revokedTokenService;
    private final TokenService tokenService;
    private final AuthSourceService authSourceService;
    private final HashPasswordGenerator hashPasswordGenerator;

    @Override
    public EmployeeProfileResponseDto getEmployeeProfile(UUID id) {
        return employeeRepository.findById(id)
                .map(employeeMapper::toEmployeeProfileResponse)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));
    }

    @Transactional
    public CreateEmployeeResponseDto createEmployee(CreateEmployeeRequestDto request,
                                                    EmployeePhotoRequestDto photoDto,
                                                    UUID adminId) {
        if (employeeRepository.existsByAccount_Login(request.getEmail())) {
            throw new ConflictException("Сотрудник с таким email уже существует");
        }

        Position position = positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new IllegalArgumentException("Должность с таким id не найдена"));
        Role mainRoleEntity = roleRepository.findById(request.getMainRole())
                .orElseThrow(() -> new IllegalArgumentException("Роль с таким id не найдена"));
        Employee manager = employeeRepository.findById(request.getManagerId())
                .orElseThrow(() -> new IllegalArgumentException("Менеджер с таким id не найден"));

        Account account = employeeMapper.toAccount(request);
        String password = passwordGenerator.generate();
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(password);
        account.setPassword(hashPassword);

        Employee employee = employeeMapper.toEmployeeResponse(request, account, position, manager);

        Passport passport = employeeMapper.toPassport(request, employee);
        employee.setPassport(passport);

        AccountRole mainRole = buildMainRole(account, mainRoleEntity, adminId);

        Set<AccountRole> allRoles = new HashSet<>();
        allRoles.add(mainRole);

        List<Long> roles = Optional.ofNullable(request.getAdditionalRoles())
                .orElse(Collections.emptyList());

        if (!roles.isEmpty()) {
            List<AccountRole> additionalRoles = buildAdditionalRoles(account, request, adminId);
            allRoles.addAll(additionalRoles);
        }

        account.setAccountRoles(allRoles);

        accountRepository.save(account);
        employeeRepository.save(employee);

        notificationSender.send(
                notificationMessageFactory.createUserRegistrationSuccess(
                        request.getEmail(), employee, password
                )
        );

        CreateEmployeeResponseDto createEmployeeResponseDto = new CreateEmployeeResponseDto(employee.getId());

        if (photoDto != null && photoDto.getFile() != null && !photoDto.getFile().isEmpty()) {
            employeePhotoUpdater(employee, photoDto);
        }

        return createEmployeeResponseDto;
    }

    private AccountRole buildMainRole(Account account, Role mainRoleEntity, UUID adminId) {
        return AccountRole.builder()
                .id(new AccountRoleId(account.getId(), mainRoleEntity.getRoleId()))
                .account(account)
                .role(mainRoleEntity)
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .updatedBy(adminId)
                .isDeleted(false)
                .build();
    }

    private List<AccountRole> buildAdditionalRoles(Account account, CreateEmployeeRequestDto request, UUID adminId) {
        return request.getAdditionalRoles().stream()
                .map(roleId -> {
                    Role role = roleRepository.findById(roleId)
                            .orElseThrow(() -> new IllegalArgumentException("Роль с таким id не найдена"));
                    return AccountRole.builder()
                            .id(new AccountRoleId(account.getId(), roleId))
                            .account(account)
                            .role(role)
                            .isDefault(false)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .updatedBy(adminId)
                            .isDeleted(false)
                            .build();
                })
                .toList();
    }

    @Override
    @Transactional
    public EmployeeDeletionResponseDto updateEmployeeDeletionStatus(UUID id, EmployeeDeletionRequestDto employeeDeletionRequestDto) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));
        Account account = employee.getAccount();

        if (employeeDeletionRequestDto.endDate() != null) {

            if (!employeeDeletionRequestDto.endDate().isBefore(employee.getStartDate())) {

                return getEmployeeDeletionResponseDto(employeeDeletionRequestDto, employee, account);
            }
            else throw new IllegalArgumentException("Дата увольнения идёт после даты найма");
        }
        else return getEmployeeDeletionResponseDto(employeeDeletionRequestDto, employee, account);
    }

    private EmployeeDeletionResponseDto getEmployeeDeletionResponseDto(EmployeeDeletionRequestDto employeeDeletionRequestDto,
                                                                       Employee employee, Account account) {

        boolean toDelete = employeeDeletionRequestDto.isDeleted();

        employee.setIsDeleted(toDelete);
        employee.setEndDate(employeeDeletionRequestDto.endDate());

        account.setDeleted(toDelete);
        if (toDelete) {
            account.setStatus(AccountStatus.BLOCKED);
        } else {
            account.setStatus(AccountStatus.ACTIVE);
        }

        employeeRepository.save(employee);
        accountRepository.save(account);

        return employeeMapper.toEmployeeDeletionResponseDto(toDelete, account.getStatus().toString());
    }

    @Override
    public void sendRequestForEmployeeUpdate(UUID id, UpdateEmployeeDataDto updateEmployeeDataDto,
                                             EmployeePhotoRequestDto photo) {
        Employee employee = employeeRepository
                .findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));

        if (!SecurityContextHolder.getContext().getAuthentication().getName().equals(id.toString()))
            throw new AccountAccessDeniedException("Вы можете редактировать только свои данные");

        LocalDate birthday = updateEmployeeDataDto.getBirthday();
        if (birthday != null) {
            LocalDate today = LocalDate.now();
            Period age = Period.between(birthday, today);
            if (age.getYears() < AGE_OF_THE_EMPLOYEE) {
                throw new IllegalArgumentException("Сотрудник должен быть старше 14 лет");
            }
        }

        ProfileUpdatePayload payload = buildProfileUpdatePayload(employee, updateEmployeeDataDto);
        payload.setPhoto(photo);

        if (payload.isEmpty()) {
            throw new IllegalArgumentException("Нет изменений для обновления");
        }

        NotificationMessage message = notificationMessageFactory.createProfileUpdateMessage(
                employee.getAccount().getLogin(), id, updateEmployeeDataDto);
        notificationSender.send(message);
    }

    @Override
    public Page<EmployeeResponseDto> getFilteredEmployees(List<String> roles, List<String> statuses,
                                                          Pageable pageable) {
        pageable = pageable.previousOrFirst(); // корректировка для нумерации с 1

        List<String> rolesUpper = roles != null ? roles.stream().map(String::toUpperCase).toList() : null;
        List<String> statusesUpper = statuses != null ? statuses.stream().map(String::toUpperCase).toList() : null;
        pageable = updatePageableSorting(pageable);

        Specification<Employee> spec = EmployeeSpecifications.withFilters(rolesUpper, statusesUpper);

        Page<Employee> employees = employeeRepository.findAll(spec, pageable);

        return employees.map(employeeMapper::toEmployeeResponse);
    }

    @Transactional
    @Override
    public void updateEmployee(UUID id, EmployeeUpdateByAdminDto dto, MultipartFile photo, UUID adminId) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));
        Position newPosition = employee.getPosition();
        if (dto.getPersonalData().getPositionId() != null)
            newPosition = positionRepository.findById(dto.getPersonalData().getPositionId())
                    .orElseThrow(() -> new IllegalArgumentException("Некорректная должность. Выберите роль из списка"));
        employeeMapper.updateEmployee(employee, dto.getPersonalData(), newPosition);
        if (dto.getRoleData() != null)
            processAccount(employee.getAccount(), dto.getRoleData(), adminId);

        if (photo != null && !photo.isEmpty()) {
            EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(photo);
            employeePhotoUpdater(employee, photoDto);
        }

        employeeRepository.save(employee);

    }

    @Transactional
    public SuccessResponseDTO changeEmployeePassword(UUID employeeId,
                                                              ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto) {
        Employee employee = employeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));
        String newPassword = changeEmployeePasswordRequestDto.getNewPassword();
        Account account = employee.getAccount();

        oldPasswordChecker(account, newPassword);
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(newPassword);
        account.setPassword(hashPassword);

        accountRepository.save(account);

        notificationSender.send(
                notificationMessageFactory.createPasswordUpdateMessage(account.getLogin(), employeeId)
        );

        return new SuccessResponseDTO("Пароль успешно изменён");
    }

    private void oldPasswordChecker(Account account, String newPassword) {
        account.getOldPasswords().stream()
                .map(OldPassword::getPassword)
                .limit(OLD_PASSWORDS_CHECK_COUNT)
                .filter(oldPassword -> hashPasswordGenerator.verifyPassword(newPassword, oldPassword))
                .findAny()
                .ifPresent(p -> {
                    throw new PasswordUsedEarlierException();
                });
    }

    @Override
    public EmployeeByIdResponseDto getEmployeeById(UUID id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));

        EmployeeByIdResponseDto employeeByIdResponseDto = employeeMapper.toEmployeeByIdResponse(employee);
        employeeByIdResponseDto.setPhotoUri(MessageFormat.format(PHOTO_URI_TEMPLATE, id));

        return employeeByIdResponseDto;
    }

    @Override
    @Transactional
    public EmployeePhotoResponseDto getEmployeePhoto(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));

        return employeePhotoRepository.findByEmployee(employee)
                .map(employeeMapper::toEmployeePhotoResponse)
                .orElseThrow(() -> new EmployeeNotFoundException("Фото сотрудника с таким ID не найдено"));
    }

    @Override
    @Transactional
    public ChangeEmployeePasswordByAdminResponseDto changeEmployeePasswordByAdmin(
            UUID employeeId,
            ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto
    ) {
        Employee employee = employeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));
        Account account = employee.getAccount();
        String recipient = account.getLogin();
        if (account.getPassword().equals(changeEmployeePasswordByAdminRequestDto.newPassword())) {
            throw new IllegalArgumentException("Новый пароль не соответствует требованиям, " +
                    "Старый и новый пароли совпадают");
        }
        String rawPassword = changeEmployeePasswordByAdminRequestDto.newPassword();
        oldPasswordChecker(account, rawPassword);
        String hashPassword = hashPasswordGenerator.generatePasswordHashSalt(rawPassword);
        account.setPassword(hashPassword);
        accountRepository.save(account);

        authSourceService.findByEmployeeId(employeeId)
                .forEach(authSource -> revokedTokenService.revokeToken(authSource.getJti()));
        notificationSender.send(notificationMessageFactory.createPasswordUpdateByAdminMessage(recipient,
                "Ваш пароль был изменен администратором"));

        return new ChangeEmployeePasswordByAdminResponseDto(employeeId, "Пароль успешно изменен");
    }

    @Override
    @Transactional
    public PhotoUpdateResponseDto updateEmployeePhoto(UUID id, EmployeePhotoRequestDto photoDto) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));

        employeePhotoUpdater(employee, photoDto);

        return new PhotoUpdateResponseDto("Фото обновлено");
    }

    private void employeePhotoUpdater(Employee employee, EmployeePhotoRequestDto photoDto) {

        EmployeePhoto employeePhotoUpdate = employeePhotoRepository.findByEmployee_Id(employee.getId())
                .map(employeePhoto -> {
                    try {
                        return employeeMapper.toEmployeePhoto(employeePhoto, photoDto);
                    } catch (IOException e) {
                        throw new EmployeePhotoGetByteException("Ошибки при сериализация файла в бинарный вид " + e.getMessage());
                    }
                })
                .orElseGet(() -> {
                            try {
                                return EmployeePhoto.builder()
                                        .employee(employee)
                                        .filename(photoDto.getFile().getOriginalFilename())
                                        .contentType(photoDto.getFile().getContentType())
                                        .photoData(photoDto.getFile().getBytes())
                                        .uploadedAt(LocalDateTime.now())
                                        .build();
                            } catch (IOException e) {
                                throw new EmployeePhotoGetByteException("Ошибки при сериализация файла в бинарный вид" +
                                        " " + e.getMessage());
                            }
                        }
                );

        employeePhotoRepository.save(employeePhotoUpdate);
    }

    @Transactional
    public void changeEmployeeStatus(UUID employeeId, ChangeEmployeeStatusRequestDto changeEmployeeStatusRequestDto) {
        Employee employee = employeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));

        Account account = employee.getAccount();
        AccountStatus accountStatus = changeEmployeeStatusRequestDto.getStatus();

        account.setStatus(accountStatus);
        accountRepository.save(account);

        notificationSender.send(
                notificationMessageFactory.createUpdateAccountStatusMessage(account.getLogin(), employeeId, accountStatus)
        );
    }

    @Transactional
    public void changeDefaultRole(UUID accountId, ChangeDefaultRoleRequestDto request,
                                  String refreshToken) {
        UUID employeeId = accountRepository.findById(accountId)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник не найден"))
                .getEmployee()
                .getId();
        Long roleId = getRoleIdByNameElseThrow(request.getRole());

        if (!accountRoleRepository.existsByAccountIdAndRoleId(accountId, roleId)) {
            throw new AccessDeniedException("Отсутствуют права доступа");
        }

        accountRoleRepository.findAllByAccountId(accountId).forEach(accountRole -> {
            if (accountRole.getRole().getRoleId().equals(roleId)) {
                accountRole.setDefault(true);
                accountRole.setUpdatedAt(LocalDateTime.now());
                accountRole.setUpdatedBy(employeeId);
            } else if (accountRole.isDefault()) {
                accountRole.setDefault(false);
                accountRole.setUpdatedAt(LocalDateTime.now());
                accountRole.setUpdatedBy(employeeId);
            }
        });

        tokenService.refreshToken(RefreshTokenRequestDto.builder()
                .refreshToken(refreshToken)
                .build());
    }

    private Long getRoleIdByNameElseThrow(String roleName) {
        String upperCaseRoleName = roleName.toUpperCase();
        return roleRepository.findByName(upperCaseRoleName)
                .orElseThrow(() -> new IllegalArgumentException("Роль " + upperCaseRoleName + " не найдена"))
                .getRoleId();
    }

    private Employee findEmployeeByIdElseThrow(UUID id) {
        return employeeRepository
                .findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Сотрудник с таким ID не найден"));
    }

    private void processAccount(Account account, EmployeeUpdateByAdminDto.RoleData data, UUID adminId) {
        if (data.getEmail() != null)
            account.setLogin(data.getEmail());

        Set<String> allRolesFromDto = new HashSet<>();

        Optional.ofNullable(data.getAdditionalRoles())
                .ifPresent(allRolesFromDto::addAll);

        if (data.getMainRole() != null)
            allRolesFromDto.add(data.getMainRole());

        Set<AccountRole> existingRoles = account.getAccountRoles();
        Map<String, AccountRole> roleMap = existingRoles.stream()
                .filter(role -> role.getId() != null && role.getRole().getName() != null)
                .collect(Collectors.toMap(role -> role.getRole().getName(), role -> role));

        if (!existingRoles.isEmpty()) {
            existingRoles.clear();
        }

        List<Role> neededRoles = roleRepository.findAllByNameIn(allRolesFromDto);
        if (neededRoles.isEmpty()) {
            throw new RoleNotFoundException("Roles not found");
        }

        Set<AccountRole> accountRoles = new HashSet<>();
        for (Role role : neededRoles) {
            AccountRole accountRole = roleMap.get(role.getName());
            if (accountRole == null) {
                // Создаем новый, если роли нет
                accountRole = AccountRole.builder()
                        .id(new AccountRoleId(account.getId(), role.getRoleId()))
                        .account(account)
                        .role(role)
                        .isDefault(role.getName().equals(data.getMainRole()))
                        .isDeleted(false)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .updatedBy(adminId)
                        .build();
            } else {
                // Обновляем существующий
                accountRole.setDefault(role.getName().equals(data.getMainRole()));
                accountRole.setDeleted(false);
                accountRole.setUpdatedAt(LocalDateTime.now());
                accountRole.setUpdatedBy(adminId);
            }
            accountRoles.add(accountRole);
        }
        account.getAccountRoles().addAll(accountRoles);
    }

    private Pageable updatePageableSorting(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return pageable;
        }

        List<Sort.Order> updatedOrders = pageable.getSort().stream()
                .map(order -> {
                    String property = order.getProperty();
                    boolean isDescending = property.startsWith("-");

                    return new Sort.Order(
                            isDescending ? Sort.Direction.DESC : Sort.Direction.ASC,
                            isDescending ? property.substring(1) : property
                    );
                })
                .toList();

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(updatedOrders));
    }

    private ProfileUpdatePayload buildProfileUpdatePayload(Employee employee, UpdateEmployeeDataDto request) {
        ProfileUpdatePayload.ProfileUpdatePayloadBuilder builder = ProfileUpdatePayload.builder()
                .id(employee.getId());

        if (request.getFirstName() != null && !request.getFirstName().equals(employee.getFirstName())) {
            builder.firstName(request.getFirstName());
        }
        if (request.getMiddleName() != null && !request.getMiddleName().equals(employee.getMiddleName())) {
            builder.middleName(request.getMiddleName());
        }
        if (request.getLastName() != null && !request.getLastName().equals(employee.getLastName())) {
            builder.lastName(request.getLastName());
        }
        if (request.getBirthday() != null && !request.getBirthday().equals(employee.getBirthday())) {
            builder.birthday(request.getBirthday());
        }
        if (request.getEmail() != null && !request.getEmail().equals(employee.getAccount().getLogin())) {
            builder.email(request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(employee.getNumber())) {
            builder.phoneNumber(request.getPhoneNumber());
        }

        return builder.build();
    }

}
