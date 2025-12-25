package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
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
import aston.lab.employeeserver.service.ProfileService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final AuthorizationClient authClient;
    private final EmployeeRepository employeeRepository;
    private final EmployeeResponseMapper employeeResponseMapper;
    private final NotificationSender notificationSender;
    private final NotificationMessageFactory notificationMessageFactory;

    @Override
    public EmployeeProfileResponseDto getEmployeeProfile(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник с таким ID не найден"));

        UUID accountId = employee.getAccountId();

        List<AccountDto> accounts = authClient.getAccountsByIds(List.of(accountId));

        AccountDto account = accounts.stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Аккаунт сотрудника не найден"));

        return employeeResponseMapper.toEmployeeProfileResponse(employee, account, buildPhotoUrl(id));
    }

    @Override
    public void sendRequestForEmployeeUpdate(
            UUID employeeId, UpdateEmployeeDataDto updateEmployeeDataDto,
            EmployeePhotoRequestDto photoDto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник с таким ID не найден"));

        String employeeEmail = getEmailByAccountId(employeeId);

        ProfileUpdatePayload payload = buildProfileUpdatePayload(employee, updateEmployeeDataDto);
        payload.setEmail(employeeEmail);
        payload.setPhoto(photoDto);

        if (payload.isEmpty()) {
            throw new IllegalArgumentException("Нет изменений для обновления");
        }

        NotificationMessage message = notificationMessageFactory.createProfileUpdateMessage(
                employeeEmail, employeeId, payload);
        notificationSender.send(message);
    }

    String getEmailByAccountId(UUID employeeId) {
        List<AccountDto> accounts = authClient.getAccountsByIds(List.of(employeeId));
        return accounts.stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Аккаунт не найден"))
                .email();
    }

    private String buildPhotoUrl(UUID employeeId) {
        return "/api/v1/employees/" + employeeId + "/photo";
    }

    public ProfileUpdatePayload buildProfileUpdatePayload(Employee employee, UpdateEmployeeDataDto dto) {
        ProfileUpdatePayload.ProfileUpdatePayloadBuilder builder = ProfileUpdatePayload.builder()
                .id(employee.getId());
        Field[] fields = UpdateEmployeeDataDto.class.getDeclaredFields();
        for (Field value : fields) {
            value.setAccessible(true);
            Field target = ReflectionUtils.findField(builder.getClass(), value.getName());
            Objects.requireNonNull(target).setAccessible(true);
            Field check = ReflectionUtils.findField(employee.getClass(), value.getName());
            if (check != null)
                check.setAccessible(true);
            else continue;
            Object value0 = ReflectionUtils.getField(value, dto);
            if (value0 != null &&
                    !Objects.equals(value0, ReflectionUtils.getField(check, employee)))
                ReflectionUtils.setField(target, builder, value0);
        }
        return builder.build();
    }

}
