package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.employeeserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.employeeserver.factory.NotificationMessageFactory;
import aston.lab.employeeserver.mapper.EmployeeResponseMapper;
import aston.lab.employeeserver.notification.NotificationMessage;
import aston.lab.employeeserver.notification.NotificationSender;
import aston.lab.employeeserver.notification.message.envelope.payload.ProfileUpdatePayload;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProfileServiceImplTest {

    @Mock
    private AuthorizationClient authorizationClient;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeResponseMapper employeeResponseMapper;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @InjectMocks
    private ProfileServiceImpl profileService;

    private final UUID employeeId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID accountId = UUID.randomUUID();

    @Test
    @DisplayName("Успешное получение профиля сотрудника")
    void getEmployeeProfile_success() {
        Employee employee = Employee.builder()
                .id(employeeId)
                .firstName("Иван")
                .middleName("Иванович")
                .lastName("Иванов")
                .birthday(LocalDate.of(1990, 5, 1))
                .phoneNumber("79123456789")
                .accountId(accountId)
                .build();

        AccountDto account = AccountDto.builder()
                .accountId(accountId)
                .email("ivanov@example.com")
                .roleId(1L)
                .additionalRoles(List.of(2L))
                .status(AccountStatus.ACTIVE)
                .build();

        String photoUrl = "/api/v1/employees/" + employeeId + "/photo";

        EmployeeProfileResponseDto expectedResponse = EmployeeProfileResponseDto.builder()
                .employeeId(employeeId)
                .firstName("Иван")
                .middleName("Иванович")
                .lastName("Иванов")
                .birthday(LocalDate.of(1990, 5, 1))
                .position("Менеджер")
                .email("ivanov@example.com")
                .phoneNumber("79123456789")
                .role("1")
                .additionalRoles(List.of(2L))
                .photoUri(photoUrl)
                .build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(authorizationClient.getAccountsByIds(List.of(accountId))).thenReturn(List.of(account));
        when(employeeResponseMapper.toEmployeeProfileResponse(eq(employee), eq(account), eq(photoUrl))).thenReturn(expectedResponse);

        EmployeeProfileResponseDto result = profileService.getEmployeeProfile(employeeId);

        assertEquals(expectedResponse.getEmployeeId(), result.getEmployeeId());
        assertEquals("Иван", result.getFirstName());
        assertEquals("ivanov@example.com", result.getEmail());
        assertEquals(photoUrl, result.getPhotoUri());

        verify(employeeRepository).findById(employeeId);
        verify(authorizationClient).getAccountsByIds(List.of(accountId));
        verify(employeeResponseMapper).toEmployeeProfileResponse(eq(employee), eq(account), eq(photoUrl));
    }

    @Test
    @DisplayName("Исключение при не найденном сотруднике")
    void getEmployeeProfile_employeeNotFound_exception() {
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> profileService.getEmployeeProfile(employeeId));
        assertEquals("Сотрудник с таким ID не найден", exception.getMessage());

        verify(employeeRepository).findById(employeeId);
        verifyNoInteractions(authorizationClient, employeeResponseMapper);
    }

    @Test
    @DisplayName("Исключение при не найденном аккаунте")
    void getEmployeeProfile_accountNotFound_exception() {
        Employee employee = Employee.builder().id(employeeId).accountId(accountId).build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(authorizationClient.getAccountsByIds(List.of(accountId))).thenReturn(List.of());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> profileService.getEmployeeProfile(employeeId));
        assertEquals("Аккаунт сотрудника не найден", exception.getMessage());

        verify(employeeRepository).findById(employeeId);
        verify(authorizationClient).getAccountsByIds(List.of(accountId));
        verifyNoInteractions(employeeResponseMapper);
    }

    @Test
    @DisplayName("Успешная отправка запроса на обновление профиля с изменениями")
    void sendRequestForEmployeeUpdate_withChanges_success() {
        // Given
        Employee employee = Employee.builder()
                .id(employeeId)
                .firstName("Иван")
                .phoneNumber("old_phone")
                .accountId(accountId)
                .build();

        String email = "ivanov@example.com";

        UpdateEmployeeDataDto dto = UpdateEmployeeDataDto.builder()
                .firstName("Иван Петрович")
                .phoneNumber("new_phone")
                .build();

        EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(mock(MultipartFile.class));  // Mock file

        NotificationMessage mockMessage = mock(NotificationMessage.class);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(authorizationClient.getAccountsByIds(List.of(employeeId))).thenReturn(List.of(
                AccountDto.builder().accountId(accountId).email(email).build()
        ));
        when(notificationMessageFactory.createProfileUpdateMessage(eq(email), eq(employeeId), any(ProfileUpdatePayload.class))).thenReturn(mockMessage);

        profileService.sendRequestForEmployeeUpdate(employeeId, dto, photoDto);

        verify(employeeRepository).findById(employeeId);
        verify(authorizationClient).getAccountsByIds(List.of(employeeId));
        verify(notificationMessageFactory).createProfileUpdateMessage(eq(email), eq(employeeId), any(ProfileUpdatePayload.class));
        verify(notificationSender).send(eq(mockMessage));
    }

    @Test
    @DisplayName("Отправка запроса на обновление без изменений")
    void sendRequestForEmployeeUpdate_noChanges_success() {
        Employee employee = Employee.builder().id(employeeId).accountId(accountId).firstName("Иван").build();

        String email = "ivanov@example.com";

        UpdateEmployeeDataDto dto = UpdateEmployeeDataDto.builder()
                .firstName("Иван")
                .build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(authorizationClient.getAccountsByIds(List.of(employeeId))).thenReturn(List.of(
                AccountDto.builder().accountId(accountId).email(email).build()
        ));

        NotificationMessage mockMessage = mock(NotificationMessage.class);
        when(notificationMessageFactory.createProfileUpdateMessage(eq(email), eq(employeeId), any(ProfileUpdatePayload.class))).thenReturn(mockMessage);

        profileService.sendRequestForEmployeeUpdate(employeeId, dto, null);

        verify(employeeRepository).findById(employeeId);
        verify(authorizationClient).getAccountsByIds(List.of(employeeId));
        verify(notificationMessageFactory).createProfileUpdateMessage(eq(email), eq(employeeId), any(ProfileUpdatePayload.class));
        verify(notificationSender).send(eq(mockMessage));
    }

    @Test
    @DisplayName("Исключение при не найденном сотруднике в запросе обновления")
    void sendRequestForEmployeeUpdate_employeeNotFound_exception() {
        // Given
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        UpdateEmployeeDataDto dto = UpdateEmployeeDataDto.builder().build();
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> profileService.sendRequestForEmployeeUpdate(employeeId, dto, null));
        assertEquals("Сотрудник с таким ID не найден", exception.getMessage());

        verify(employeeRepository).findById(employeeId);
        verifyNoInteractions(authorizationClient, notificationMessageFactory, notificationSender);
    }

}
