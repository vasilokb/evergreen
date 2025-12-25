package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.repository.EmployeeRepository;
import aston.lab.authorizationserver.service.RemovedEmployeeCleanUpScheduler;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RemovedEmployeeCleanUpSchedulerImpl implements RemovedEmployeeCleanUpScheduler {

    private final EmployeeRepository employeeRepository;

    @Value("${scheduler.cleanup.delete-employee-threshold-months}")
    private int deleteEmployeeThresholdMonths;

    @Override
    @Scheduled(cron = "${scheduler.cleanup.cron}")
    public void cleanupDeletedEmployees() {

        LocalDate thresholdDate = LocalDate.now().minusMonths(deleteEmployeeThresholdMonths);
        log.info("Запуск очистки данных удалённых сотрудников. Пороговая дата: {}", thresholdDate);

        List<Employee> employeesToDelete = employeeRepository.findByIsDeletedTrueAndEndDateBefore(thresholdDate);

        employeeRepository.deleteAll(employeesToDelete);
        log.info("Удалено сотрудников: {}", employeesToDelete.size());
    }

}