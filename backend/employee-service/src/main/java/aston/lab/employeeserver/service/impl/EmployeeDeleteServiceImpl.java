package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.repository.EmployeeRepository;
import aston.lab.employeeserver.dto.request.EmployeeDeletionRequestDto;
import aston.lab.employeeserver.service.EmployeeDeleteService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeDeleteServiceImpl implements EmployeeDeleteService {

    private final EmployeeRepository employeeRepository;

    @Override
    public void deleteEmployee(UUID id, EmployeeDeletionRequestDto employeeDeletionRequestDto) {
        log.info("Попытка обновления статуса удаления сотрудника с ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник с таким ID не найден"));

        employee.setDeleted(employeeDeletionRequestDto.getDeleted());
        employee.setEndDate(employeeDeletionRequestDto.getEndDate());

        employeeRepository.save(employee);

        log.info("Статус удаления для сотрудника с ID {} успешно обновлен. Новый статус: {}, новая дата окончания: {}",
                id, employee.getDeleted(), employee.getEndDate());
    }

}
