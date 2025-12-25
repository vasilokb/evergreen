package aston.lab.docstorage.data.repository;

import aston.lab.docstorage.data.model.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface DocumentStatusRepository extends JpaRepository<DocumentStatus, UUID> {

}
