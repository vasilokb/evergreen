package aston.lab.employeeserver.service;

import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import java.util.UUID;

public interface EmployeePhotoService {

    EmployeePhoto getPhotoByEmployeeId(UUID employeeId);

}
