package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Passport;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.EmployeePhotoRepository;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.data.postgres.repository.PassportRepository;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.response.AccountCreateResponseDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import aston.lab.employeeserver.dto.response.CreateEmployeeResponseDto;
import aston.lab.employeeserver.factory.NotificationMessageFactory;
import aston.lab.employeeserver.mapper.EmployeeMapper;
import aston.lab.employeeserver.mapper.PassportMapper;
import aston.lab.employeeserver.notification.NotificationMessage;
import aston.lab.employeeserver.notification.NotificationSender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeCreateServiceImplTest {

    @Mock
    private AuthorizationClient authorizationClient;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private PassportMapper passportMapper;

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private EmployeePhotoRepository employeePhotoRepository;

    @Mock
    private PassportRepository passportRepository;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @InjectMocks
    private EmployeeCreateServiceImpl employeeCreateService;

    private final UUID positionId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private final UUID managerId = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private final UUID newEmployeeId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID accountId = UUID.randomUUID();

    @Test
    @DisplayName("Успешное создание сотрудника с фото")
    void createEmployee_withPhoto_success() throws IOException {
        CreateEmployeeRequestDto request = CreateEmployeeRequestDto.builder()
                .firstName("Иван")
                .lastName("Иванов")
                .birthday("1991-11-11")
                .startDate("2023-01-01")
                .positionId(positionId)
                .managerId(managerId)
                .email("ivan@example.com")
                .phoneNumber("79123456789")
                .series("1234")
                .numberPass("567890")
                .issuedBy("ОВД")
                .divisionCode("770-001")
                .registrationAddress("Адрес")
                .passIssuedOn(LocalDate.of(2010, 5, 15))
                .mainRole(1L)
                .additionalRoles(List.of(2L))
                .accountId(accountId)
                .build();

        Position position = Position.builder()
                .id(positionId)
                .name("Developer")
                .deleted(false)
                .build();

        Employee manager = Employee.builder()
                .id(managerId)
                .firstName("Менеджер")
                .build();

        Employee mappedEmployee = Employee.builder()
                .id(newEmployeeId)
                .firstName("Иван")
                .lastName("Иванов")
                .birthday(LocalDate.parse(request.getBirthday()))
                .startDate(LocalDate.parse(request.getStartDate()))
                .position(position)
                .manager(manager)
                .phoneNumber(request.getPhoneNumber())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deleted(false)
                .accountId(accountId)
                .build();

        mappedEmployee.setPassport(mock(Passport.class));

        Passport mappedPassport = Passport.builder()
                .series(request.getSeries())
                .number(request.getNumberPass())
                .issuedBy(request.getIssuedBy())
                .divisionCode(request.getDivisionCode())
                .registrationAddress(request.getRegistrationAddress())
                .passIssuedOn(request.getPassIssuedOn())
                .employee(mappedEmployee)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deleted(false)
                .build();

        AccountCreateResponseDto accountCreateResponse = new AccountCreateResponseDto(accountId);

        NotificationMessage mockNotification = mock(NotificationMessage.class);

        MockMultipartFile mockFile = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "photo data".getBytes());

        when(positionRepository.findById(positionId)).thenReturn(Optional.of(position));
        when(employeeRepository.findById(managerId)).thenReturn(Optional.of(manager));
        when(employeeMapper.toEmployee(eq(request), eq(position), eq(manager))).thenReturn(mappedEmployee);
        when(employeeRepository.save(any(Employee.class))).thenReturn(mappedEmployee, mappedEmployee);
        when(passportMapper.toPassport(eq(request), eq(mappedEmployee))).thenReturn(mappedPassport);
        when(passportRepository.save(any(Passport.class))).thenReturn(mappedPassport);
        when(authorizationClient.createEmployeeAccount(any(AccountResponseDto.class))).thenReturn(accountCreateResponse);
        when(notificationMessageFactory.createUserRegistrationSuccess(eq(request.getEmail()), eq(mappedEmployee))).thenReturn(mockNotification);

        CreateEmployeeResponseDto result = employeeCreateService.createEmployee(request, new EmployeePhotoRequestDto(mockFile));

        assertEquals("201", result.getStatus());
        assertEquals("Сотрудник успешно создан", result.getMessage());
        assertEquals(newEmployeeId, result.getEmployeeId());

        verify(positionRepository).findById(positionId);
        verify(employeeRepository).findById(managerId);
        verify(employeeMapper).toEmployee(eq(request), eq(position), eq(manager));
        verify(employeeRepository, times(3)).save(any(Employee.class));
        verify(passportMapper).toPassport(eq(request), eq(mappedEmployee));
        verify(passportRepository).save(mappedPassport);
        verify(authorizationClient).createEmployeeAccount(argThat(dto ->
                AccountStatus.ACTIVE.equals(dto.getStatus()) &&
                        request.getEmail().equals(dto.getEmail()) &&
                        request.getMainRole().equals(dto.getRoleId()) &&
                        request.getAdditionalRoles().equals(dto.getAdditionalRoles()) &&
                        newEmployeeId.equals(dto.getEmployeeId())
        ));
        verify(notificationMessageFactory).createUserRegistrationSuccess(eq(request.getEmail()), eq(mappedEmployee));
        verify(notificationSender).send(eq(mockNotification));
        verify(employeePhotoRepository).save(argThat(photo ->
                "photo.jpg".equals(photo.getFilename()) &&
                        "image/jpeg".equals(photo.getContentType()) &&
                        java.util.Arrays.equals("photo data".getBytes(), photo.getPhotoData())
        ));
    }

    @Test
    @DisplayName("Успешное создание сотрудника без фото")
    void createEmployee_withoutPhoto_success() throws IOException {
        CreateEmployeeRequestDto request = CreateEmployeeRequestDto.builder()
                .firstName("Иван")
                .lastName("Иванов")
                .birthday("1991-11-11")
                .startDate("2023-01-01")
                .positionId(positionId)
                .managerId(managerId)
                .email("ivan@example.com")
                .phoneNumber("79123456789")
                .series("1234")
                .numberPass("567890")
                .issuedBy("ОВД")
                .divisionCode("770-001")
                .registrationAddress("Адрес")
                .passIssuedOn(LocalDate.of(2010, 5, 15))
                .mainRole(1L)
                .additionalRoles(List.of())
                .accountId(accountId)
                .build();

        Position position = Position.builder().id(positionId).build();
        Employee manager = Employee.builder().id(managerId).build();
        Employee mappedEmployee = Employee.builder().id(newEmployeeId).build();
        mappedEmployee.setPassport(mock(Passport.class));
        Passport mappedPassport = Passport.builder().build();
        AccountCreateResponseDto accountCreateResponse = new AccountCreateResponseDto(accountId);
        NotificationMessage mockNotification = mock(NotificationMessage.class);

        when(positionRepository.findById(positionId)).thenReturn(Optional.of(position));
        when(employeeRepository.findById(managerId)).thenReturn(Optional.of(manager));
        when(employeeMapper.toEmployee(any(), any(), any())).thenReturn(mappedEmployee);
        when(employeeRepository.save(any(Employee.class))).thenReturn(mappedEmployee, mappedEmployee);
        when(passportMapper.toPassport(any(), any())).thenReturn(mappedPassport);
        when(passportRepository.save(any(Passport.class))).thenReturn(mappedPassport);
        when(authorizationClient.createEmployeeAccount(any())).thenReturn(accountCreateResponse);
        when(notificationMessageFactory.createUserRegistrationSuccess(anyString(), any())).thenReturn(mockNotification);

        CreateEmployeeResponseDto result = employeeCreateService.createEmployee(request, null);

        assertEquals("201", result.getStatus());
        assertEquals("Сотрудник успешно создан", result.getMessage());
        assertEquals(newEmployeeId, result.getEmployeeId());

        verify(positionRepository).findById(positionId);
        verify(employeeRepository).findById(managerId);
        verify(employeeMapper).toEmployee(eq(request), eq(position), eq(manager));
        verify(employeeRepository, times(3)).save(any(Employee.class));
        verify(passportMapper).toPassport(eq(request), eq(mappedEmployee));
        verify(passportRepository).save(mappedPassport);
        verify(authorizationClient).createEmployeeAccount(any(AccountResponseDto.class));
        verify(notificationMessageFactory).createUserRegistrationSuccess(eq(request.getEmail()), any(Employee.class));
        verify(notificationSender).send(eq(mockNotification));
        verifyNoInteractions(employeePhotoRepository);
    }

    @Test
    @DisplayName("Исключение при не найденной должности")
    void createEmployee_positionNotFound_exception() {
        CreateEmployeeRequestDto request = CreateEmployeeRequestDto.builder()
                .positionId(positionId)
                .managerId(managerId)
                .build();

        when(positionRepository.findById(positionId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeCreateService.createEmployee(request, null));
        assertEquals("Должность не найдена", exception.getMessage());

        verify(positionRepository).findById(positionId);
        verifyNoMoreInteractions(employeeRepository, employeeMapper, passportMapper, passportRepository, authorizationClient, notificationSender, notificationMessageFactory, employeePhotoRepository);
    }

    @Test
    @DisplayName("Исключение при не найденном менеджере")
    void createEmployee_managerNotFound_exception() {
        CreateEmployeeRequestDto request = CreateEmployeeRequestDto.builder()
                .positionId(positionId)
                .managerId(managerId)
                .build();

        Position position = Position.builder().id(positionId).build();
        when(positionRepository.findById(positionId)).thenReturn(Optional.of(position));
        when(employeeRepository.findById(managerId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeCreateService.createEmployee(request, null));
        assertEquals("Менеджер не найден", exception.getMessage());

        verify(positionRepository).findById(positionId);
        verify(employeeRepository).findById(managerId);
        verifyNoMoreInteractions(employeeMapper, passportMapper, passportRepository, authorizationClient, notificationSender, notificationMessageFactory, employeePhotoRepository);
    }

    @Test
    @DisplayName("Исключение при ошибке сохранения фото (IOException)")
    void createEmployee_photoIOException_exception() throws IOException {
        CreateEmployeeRequestDto request = CreateEmployeeRequestDto.builder()
                .positionId(positionId)
                .managerId(managerId)
                .email("ivan@example.com")
                .build();

        Position position = Position.builder().id(positionId).build();
        Employee manager = Employee.builder().id(managerId).build();
        Employee employee = Employee.builder().id(newEmployeeId).build();
        Passport passport = Passport.builder().build();
        AccountCreateResponseDto accountResponse = new AccountCreateResponseDto(accountId);
        NotificationMessage mockNotification = mock(NotificationMessage.class);

        when(positionRepository.findById(positionId)).thenReturn(Optional.of(position));
        when(employeeRepository.findById(managerId)).thenReturn(Optional.of(manager));
        when(employeeMapper.toEmployee(any(), any(), any())).thenReturn(employee);
        when(employeeRepository.save(any())).thenReturn(employee, employee);
        when(passportMapper.toPassport(any(), any())).thenReturn(passport);
        when(passportRepository.save(any())).thenReturn(passport);
        when(authorizationClient.createEmployeeAccount(any())).thenReturn(accountResponse);
        when(notificationMessageFactory.createUserRegistrationSuccess(anyString(), any())).thenReturn(mockNotification);

        MultipartFile failingFile = mock(MultipartFile.class);
        when(failingFile.getBytes()).thenThrow(new IOException("IO error"));
        when(failingFile.getOriginalFilename()).thenReturn("fail.jpg");
        when(failingFile.getContentType()).thenReturn("image/jpeg");

        assertThrows(IOException.class,
                () -> employeeCreateService.createEmployee(request, new EmployeePhotoRequestDto(failingFile)));

        verify(notificationSender).send(eq(mockNotification));
        verifyNoInteractions(employeePhotoRepository);
    }

}
