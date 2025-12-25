package aston.lab.docstorage.data.repository;

import aston.lab.docstorage.data.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {

}
