package aston.lab.employeeserver.service;

import java.util.UUID;

public interface EmployeeNotificationService {

    void notifyOnSuccessfulRegistration(UUID employeeId, String firstName, String middleName, String lastName, String password);

}
