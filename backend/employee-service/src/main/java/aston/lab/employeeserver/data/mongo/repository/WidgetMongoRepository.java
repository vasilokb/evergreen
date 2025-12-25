package aston.lab.employeeserver.data.mongo.repository;

import aston.lab.employeeserver.data.mongo.model.WidgetMongo;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.UUID;

public interface WidgetMongoRepository extends MongoRepository<WidgetMongo, UUID> {

}
