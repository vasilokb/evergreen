package aston.lab.employeeserver.data.postgres.repository;

import aston.lab.employeeserver.data.postgres.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

}
