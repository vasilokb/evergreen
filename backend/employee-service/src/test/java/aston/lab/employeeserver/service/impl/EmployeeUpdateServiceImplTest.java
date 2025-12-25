package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.EmployeePhotoRepository;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import aston.lab.employeeserver.mapper.AccountMapper;
import aston.lab.employeeserver.mapper.EmployeeResponseMapper;
import aston.lab.employeeserver.mapper.EmployeeUpdateMapper;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeUpdateServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private EmployeePhotoRepository employeePhotoRepository;

    @Mock
    private EmployeeUpdateMapper employeeUpdateMapper;

    @Mock
    private AuthorizationClient authorizationClient;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private EmployeeResponseMapper employeeResponseMapper;

    @InjectMocks
    private EmployeeUpdateServiceImpl employeeService;

    private final UUID employeeId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID newPositionId = UUID.fromString("987fcdeb-1234-5678-9abc-def012345678");
    private final UUID positionId = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private final UUID photoId = UUID.fromString("abcdef12-3456-7890-abcd-ef1234567890");

    @Test
    @DisplayName("Успешное обновление сотрудника")
    void updateEmployee_success() throws IOException {
        Position oldPosition = Position.builder()
                .id(positionId)
                .name("Старая должность")
                .deleted(false)
                .build();

        Employee mockEmployee = Employee.builder()
                .id(employeeId)
                .firstName("СтароеИмя")
                .lastName("СтараяФамилия")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2020, 1, 1))
                .endDate(null)
                .position(oldPosition)
                .phoneNumber("old_phone")
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .deleted(false)
                .accountId(UUID.randomUUID())
                .build();

        Employee spyEmployee = spy(mockEmployee);

        Position newPosition = Position.builder()
                .id(newPositionId)
                .name("Новая должность")
                .deleted(false)
                .build();

        EmployeePhoto mockEmployeePhoto = spy(EmployeePhoto.builder()
                .id(photoId)
                .employee(mockEmployee)
                .filename("old_photo.jpg")
                .contentType("image/jpeg")
                .photoData(new byte[0])
                .uploadedAt(LocalDateTime.now().minusDays(1))
                .build());
        when(spyEmployee.getPhoto()).thenReturn(mockEmployeePhoto);

        EmployeePhoto savedPhoto = EmployeePhoto.builder()
                .id(photoId)
                .employee(spyEmployee)
                .filename("old_photo.jpg")  // Не меняется
                .contentType("image/jpeg")
                .photoData("new photo data".getBytes())
                .uploadedAt(LocalDateTime.now())
                .build();
        when(employeePhotoRepository.save(any(EmployeePhoto.class))).thenReturn(savedPhoto);

        AccountDto mockAccountDto = AccountDto.builder()
                .accountId(employeeId)
                .email("old@example.com")
                .roleId(0L)
                .additionalRoles(List.of())
                .status(AccountStatus.ACTIVE)
                .build();

        AccountResponseDto mockAccountResponseDto = AccountResponseDto.builder()
                .employeeId(employeeId)
                .email("old@example.com")
                .roleId(0L)
                .additionalRoles(List.of())
                .status(AccountStatus.ACTIVE)
                .build();

        AccountDto updatedAccountDto = AccountDto.builder()
                .accountId(employeeId)
                .email("new@example.com")
                .roleId(1L)
                .additionalRoles(List.of(2L, 3L))
                .status(AccountStatus.ACTIVE)
                .build();

        Employee savedEmployee = Employee.builder()
                .firstName("Иван")
                .lastName("Иванов")
                .position(newPosition)
                .updatedAt(LocalDateTime.now())
                .build();

        EmployeeUpdateResponseDto.EmployeeUpdateDto expectedUpdateDto = EmployeeUpdateResponseDto.EmployeeUpdateDto.builder()
                .id(employeeId)
                .firstName("Иван")
                .lastName("Иванов")
                .email("new@example.com")
                .mainRole(1L)
                .additionalRoles(List.of(2L, 3L))
                .build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(spyEmployee));
        when(positionRepository.findById(newPositionId)).thenReturn(Optional.of(newPosition));
        when(authorizationClient.getAccountsByIds(List.of(employeeId))).thenReturn(List.of(mockAccountDto));
        when(accountMapper.toAccountResponseDto(eq(mockAccountDto), eq(employeeId))).thenReturn(mockAccountResponseDto);
        when(authorizationClient.updateEmployeeAccount(any(AccountResponseDto.class))).thenReturn(updatedAccountDto);
        when(employeeRepository.saveAndFlush(any(Employee.class))).thenReturn(savedEmployee);
        when(employeeResponseMapper.toEmployeeUpdateDto(eq(savedEmployee), eq(updatedAccountDto))).thenReturn(expectedUpdateDto);

        EmployeeUpdateRequestDto.PersonalData personalData = EmployeeUpdateRequestDto.PersonalData.builder()
                .firstName("Иван")
                .lastName("Иванов")
                .positionId(newPositionId)
                .build();

        EmployeeUpdateRequestDto.RoleData roleData = EmployeeUpdateRequestDto.RoleData.builder()
                .mainRole(1L)
                .additionalRoles(List.of(2L, 3L))
                .email("new@example.com")
                .build();

        EmployeeUpdateRequestDto requestDto = EmployeeUpdateRequestDto.builder()
                .personalData(personalData)
                .roleData(roleData)
                .build();

        MockMultipartFile mockFile = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "new photo data".getBytes());
        EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(mockFile);

        EmployeeUpdateResponseDto result = employeeService.updateEmployee(employeeId, requestDto, photoDto);

        assertEquals("Данные сотрудника успешно обновлены", result.getMessage());
        assertNotNull(result.getEmployeeUpdateDto());
        EmployeeUpdateResponseDto.EmployeeUpdateDto updateDto = result.getEmployeeUpdateDto();
        assertEquals(employeeId, updateDto.getId());
        assertEquals("Иван", updateDto.getFirstName());
        assertEquals("Иванов", updateDto.getLastName());
        assertEquals("new@example.com", updateDto.getEmail());
        assertEquals(1L, updateDto.getMainRole());
        assertEquals(2, updateDto.getAdditionalRoles().size());
        assertTrue(updateDto.getAdditionalRoles().contains(2L));
        assertTrue(updateDto.getAdditionalRoles().contains(3L));

        verify(employeeRepository).findById(employeeId);
        verify(positionRepository).findById(newPositionId);
        verify(employeeUpdateMapper).updateEmployee(eq(spyEmployee), eq(personalData), eq(newPosition));
        verify(authorizationClient).getAccountsByIds(List.of(employeeId));
        verify(accountMapper).toAccountResponseDto(eq(mockAccountDto), eq(employeeId));
        verify(accountMapper).updateAccountResponseDto(eq(mockAccountResponseDto), eq(roleData), eq(employeeId), eq(AccountStatus.ACTIVE));
        verify(authorizationClient).updateEmployeeAccount(any(AccountResponseDto.class));
        verify(employeeRepository).saveAndFlush(any(Employee.class));
        verify(employeeResponseMapper).toEmployeeUpdateDto(eq(savedEmployee), eq(updatedAccountDto));

        verify(spyEmployee).getPhoto();
        verify(mockEmployeePhoto).setPhotoData(eq("new photo data".getBytes()));
        verify(mockEmployeePhoto).setContentType(eq("image/jpeg"));
        verify(mockEmployeePhoto).setUploadedAt(any(LocalDateTime.class));
        verify(employeePhotoRepository).save(eq(mockEmployeePhoto));
        verify(spyEmployee).setPhoto(eq(savedPhoto));
    }

    @Test
    @DisplayName("Обновление без смены позиции и без ролей, с новым фото (создание)")
    void updateEmployee_withoutPositionChangeAndRoles_newPhoto() throws IOException {
        Position oldPosition = Position.builder().id(positionId).build();
        Employee mockEmployee = Employee.builder()
                .id(employeeId)
                .position(oldPosition)
                .build();

        Employee spyEmployee = spy(mockEmployee);
        when(spyEmployee.getPhoto()).thenReturn(null);

        EmployeePhoto newSavedPhoto = EmployeePhoto.builder()
                .id(photoId)
                .employee(spyEmployee)
                .filename("photo.jpg")
                .contentType("image/jpeg")
                .photoData("test data".getBytes())
                .uploadedAt(LocalDateTime.now())
                .build();
        when(employeePhotoRepository.save(any(EmployeePhoto.class))).thenReturn(newSavedPhoto);

        AccountDto mockAccountDto = AccountDto.builder()
                .accountId(employeeId)
                .status(AccountStatus.ACTIVE)
                .build();

        EmployeeUpdateResponseDto.EmployeeUpdateDto expectedUpdateDto = EmployeeUpdateResponseDto.EmployeeUpdateDto.builder()
                .id(employeeId)
                .build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(spyEmployee));
        when(authorizationClient.getAccountsByIds(List.of(employeeId))).thenReturn(List.of(mockAccountDto));
        when(employeeRepository.saveAndFlush(any())).thenReturn(spyEmployee);
        when(employeeResponseMapper.toEmployeeUpdateDto(any(), any())).thenReturn(expectedUpdateDto);

        EmployeeUpdateRequestDto.PersonalData personalData = EmployeeUpdateRequestDto.PersonalData.builder()
                .firstName("Иван")
                .positionId(null)
                .build();

        EmployeeUpdateRequestDto requestDto = EmployeeUpdateRequestDto.builder()
                .personalData(personalData)
                .roleData(null)
                .build();

        MockMultipartFile mockFile = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "test data".getBytes());
        EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(mockFile);

        EmployeeUpdateResponseDto result = employeeService.updateEmployee(employeeId, requestDto, photoDto);

        assertEquals("Данные сотрудника успешно обновлены", result.getMessage());

        verify(positionRepository, never()).findById(any());
        verify(authorizationClient, never()).updateEmployeeAccount(any());

        verify(spyEmployee).getPhoto();
        verify(employeePhotoRepository).save(argThat(photo ->
                "photo.jpg".equals(photo.getFilename()) &&
                        "image/jpeg".equals(photo.getContentType()) &&
                        java.util.Arrays.equals("test data".getBytes(), photo.getPhotoData())
        ));
        verify(spyEmployee).setPhoto(eq(newSavedPhoto));
    }

    @Test
    @DisplayName("Исключение при не найденном сотруднике")
    void updateEmployee_employeeNotFound() {
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        EmployeeUpdateRequestDto requestDto = EmployeeUpdateRequestDto.builder().build();
        MockMultipartFile mockFile = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[0]);
        EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(mockFile);

        jakarta.persistence.EntityNotFoundException exception = assertThrows(
                jakarta.persistence.EntityNotFoundException.class,
                () -> employeeService.updateEmployee(employeeId, requestDto, photoDto)
        );
        assertEquals("Сотрудник не найден", exception.getMessage());

        verify(employeeRepository).findById(employeeId);
        verifyNoMoreInteractions(employeeRepository, positionRepository, authorizationClient, employeePhotoRepository);
    }

    @Test
    @DisplayName("Исключение при не найденной должности")
    void updateEmployee_positionNotFound() {
        Position oldPosition = Position.builder().id(positionId).build();
        Employee mockEmployee = Employee.builder()
                .id(employeeId)
                .position(oldPosition)
                .build();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(mockEmployee));
        when(positionRepository.findById(newPositionId)).thenReturn(Optional.empty());

        EmployeeUpdateRequestDto.PersonalData personalData = EmployeeUpdateRequestDto.PersonalData.builder()
                .positionId(newPositionId)
                .build();

        EmployeeUpdateRequestDto requestDto = EmployeeUpdateRequestDto.builder()
                .personalData(personalData)
                .build();

        MockMultipartFile mockFile = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[0]);
        EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(mockFile);

        jakarta.persistence.EntityNotFoundException exception = assertThrows(
                jakarta.persistence.EntityNotFoundException.class,
                () -> employeeService.updateEmployee(employeeId, requestDto, photoDto)
        );
        assertEquals("Должность не найдена", exception.getMessage());

        verify(positionRepository).findById(newPositionId);
        verifyNoInteractions(employeePhotoRepository);
    }

    @Test
    @DisplayName("Исключение при ошибке чтения фото (IOException)")
    void updateEmployee_photoIOException() throws IOException {
        Employee mockEmployee = Employee.builder().id(employeeId).build();
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(mockEmployee));

        MultipartFile failingFile = mock(MultipartFile.class);
        when(failingFile.getBytes()).thenThrow(new IOException("Test IO error"));
        when(failingFile.getContentType()).thenReturn("image/jpeg");
        when(failingFile.getOriginalFilename()).thenReturn("fail.jpg");
        EmployeePhotoRequestDto photoDto = new EmployeePhotoRequestDto(failingFile);

        EmployeeUpdateRequestDto requestDto = EmployeeUpdateRequestDto.builder().build();

        assertThrows(IOException.class, () -> employeeService.updateEmployee(employeeId, requestDto, photoDto));

        verifyNoInteractions(positionRepository, authorizationClient, employeeUpdateMapper);
        verifyNoInteractions(employeePhotoRepository);
    }

}
