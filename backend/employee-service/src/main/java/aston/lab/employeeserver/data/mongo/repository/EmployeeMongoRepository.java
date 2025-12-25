package aston.lab.employeeserver.data.mongo.repository;

import aston.lab.employeeserver.data.mongo.model.EmployeeMongo;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.UUID;

public interface EmployeeMongoRepository extends MongoRepository<EmployeeMongo, UUID> {

}
