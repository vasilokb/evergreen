package aston.lab.employeeserver.data.postgres.repository;

import aston.lab.employeeserver.data.postgres.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {

}
