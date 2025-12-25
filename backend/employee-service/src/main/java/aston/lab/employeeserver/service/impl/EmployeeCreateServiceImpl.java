package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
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
import aston.lab.employeeserver.notification.NotificationSender;
import aston.lab.employeeserver.service.EmployeeCreateService;
import aston.lab.employeeserver.util.EmployeeApiPaths;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeCreateServiceImpl implements EmployeeCreateService {

    private final AuthorizationClient authClient;
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final PassportMapper passportMapper;
    private final PositionRepository positionRepository;
    private final EmployeePhotoRepository employeePhotoRepository;
    private final PassportRepository passportRepository;
    private final NotificationSender notificationSender;
    private final NotificationMessageFactory notificationMessageFactory;

    @Override
    @Transactional
    public CreateEmployeeResponseDto createEmployee(CreateEmployeeRequestDto request, EmployeePhotoRequestDto photoDto) throws IOException {
        Position position = findPositionById(request.getPositionId());
        Employee manager = findManagerById(request.getManagerId());
        Employee employee = createAndSaveEmployee(request, position, manager);
        Passport passport = createAndSavePassport(request, employee);
        employee = updateEmployeeWithPassport(employee, passport);
        AccountCreateResponseDto accountCreateResponseDto = createEmployeeAccount(request, employee);
        employee = updateEmployeeWithAccountId(employee, accountCreateResponseDto.accountId());
        sendRegistrationNotification(request.getEmail(), employee);
        String photoUrl = handleEmployeePhoto(employee, photoDto);

        return buildCreateEmployeeResponseDto(employee.getId(), photoUrl);
    }

    private Position findPositionById(UUID positionId) {
        return positionRepository.findById(positionId)
                .orElseThrow(() -> new IllegalArgumentException("Должность не найдена"));
    }

    private Employee findManagerById(UUID managerId) {
        return employeeRepository.findById(managerId)
                .orElseThrow(() -> new IllegalArgumentException("Менеджер не найден"));
    }

    private Employee createAndSaveEmployee(CreateEmployeeRequestDto request, Position position, Employee manager) {
        Employee employee = employeeMapper.toEmployee(request, position, manager);
        return employeeRepository.save(employee);
    }

    private Passport createAndSavePassport(CreateEmployeeRequestDto request, Employee employee) {
        Passport passport = passportMapper.toPassport(request, employee);
        return passportRepository.save(passport);
    }

    private Employee updateEmployeeWithPassport(Employee employee, Passport passport) {
        employee.setPassport(passport);
        return employeeRepository.save(employee);
    }

    private AccountCreateResponseDto createEmployeeAccount(CreateEmployeeRequestDto request, Employee employee) {
        AccountResponseDto accountResponseDto = AccountResponseDto.builder()
                .status(AccountStatus.ACTIVE)
                .roleId(request.getMainRole())
                .additionalRoles(request.getAdditionalRoles())
                .email(request.getEmail())
                .employeeId(employee.getId())
                .build();
        return authClient.createEmployeeAccount(accountResponseDto);
    }

    private Employee updateEmployeeWithAccountId(Employee employee, UUID accountId) {
        employee.setAccountId(accountId);
        return employeeRepository.save(employee);
    }

    private void sendRegistrationNotification(String email, Employee employee) {
        notificationSender.send(
                notificationMessageFactory.createUserRegistrationSuccess(email, employee)
        );
    }

    private String handleEmployeePhoto(Employee employee, EmployeePhotoRequestDto photoDto) throws IOException {
        if (photoDto == null || photoDto.getFile() == null || photoDto.getFile().isEmpty()) {
            return null;
        }

        EmployeePhoto employeePhoto = EmployeePhoto.builder()
                .employee(employee)
                .filename(photoDto.getFile().getOriginalFilename())
                .contentType(photoDto.getFile().getContentType())
                .photoData(photoDto.getFile().getBytes())
                .uploadedAt(LocalDateTime.now())
                .build();

        employeePhotoRepository.save(employeePhoto);
        return EmployeeApiPaths.buildPhotoUrl(employee.getId());
    }

    private CreateEmployeeResponseDto buildCreateEmployeeResponseDto(UUID employeeId, String photoUrl) {
        return new CreateEmployeeResponseDto(
                "201",
                "Сотрудник успешно создан",
                employeeId
                //photoUrl
        );
    }

}
