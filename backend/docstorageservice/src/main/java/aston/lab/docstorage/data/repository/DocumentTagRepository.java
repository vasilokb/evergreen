package aston.lab.docstorage.data.repository;

import aston.lab.docstorage.data.model.DocumentTag;
import aston.lab.docstorage.data.model.DocumentTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentTagRepository extends JpaRepository<DocumentTag, DocumentTagId> {

}
