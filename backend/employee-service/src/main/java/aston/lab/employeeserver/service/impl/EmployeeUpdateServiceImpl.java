package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.AuthorizationClient;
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
import aston.lab.employeeserver.service.EmployeeUpdateService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeUpdateServiceImpl implements EmployeeUpdateService {

    private final AuthorizationClient authClient;
    private final EmployeeRepository employeeRepository;
    private final EmployeeUpdateMapper employeeUpdateMapper;
    private final EmployeeResponseMapper employeeResponseMapper;
    private final PositionRepository positionRepository;
    private final EmployeePhotoRepository employeePhotoRepository;
    private final AccountMapper accountMapper;

    @Override
    @Transactional
    public EmployeeUpdateResponseDto updateEmployee(UUID employeeId, EmployeeUpdateRequestDto request,
                                                    EmployeePhotoRequestDto photoDto) throws IOException {
        log.info("Обновление сотрудника: {}", employeeId);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник не найден"));

        saveEmployeePhoto(employee, photoDto);

        Position position = employee.getPosition();
        if (request.getPersonalData() != null && request.getPersonalData().getPositionId() != null)
            position = positionRepository.findById(request.getPersonalData().getPositionId())
                    .orElseThrow(() -> new EntityNotFoundException("Должность не найдена"));

        employeeUpdateMapper.updateEmployee(employee, request.getPersonalData(), position);

        AccountDto accountDto = authClient.getAccountsByIds(List.of(employeeId)).get(0);
        if (request.getRoleData() != null) {
            AccountResponseDto accountUpdateDto = accountMapper.toAccountResponseDto(accountDto, employeeId);
            accountMapper.updateAccountResponseDto(accountUpdateDto, request.getRoleData(), employeeId, accountDto.status());
            accountDto = authClient.updateEmployeeAccount(accountUpdateDto);
        }
        EmployeeUpdateResponseDto.EmployeeUpdateDto employeeUpdateDto = employeeResponseMapper.toEmployeeUpdateDto(employeeRepository.saveAndFlush(employee), accountDto);
        log.info("Данные сотрудника успешно обновлены: {}", employeeId);
        return EmployeeUpdateResponseDto.builder().message("Данные сотрудника успешно обновлены")
                .employeeUpdateDto(employeeUpdateDto).build();
    }

    private void saveEmployeePhoto(Employee employee, EmployeePhotoRequestDto photoDto) throws IOException {
        EmployeePhoto employeePhoto = employee.getPhoto();
        if (photoDto != null && photoDto.getFile() != null && !photoDto.getFile().isEmpty()) {
            if (employeePhoto != null) {
                employeePhoto.setPhotoData(photoDto.getFile().getBytes());
                employeePhoto.setContentType(photoDto.getFile().getContentType());
                employeePhoto.setUploadedAt(LocalDateTime.now());
            } else {
                employeePhoto = EmployeePhoto.builder()
                        .employee(employee)
                        .filename(photoDto.getFile().getOriginalFilename())
                        .contentType(photoDto.getFile().getContentType())
                        .photoData(photoDto.getFile().getBytes())
                        .uploadedAt(LocalDateTime.now())
                        .build();
            }
            employee.setPhoto(employeePhotoRepository.save(employeePhoto));
        }
    }

}
