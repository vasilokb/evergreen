package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.OldPassword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OldPasswordRepository extends JpaRepository<OldPassword, UUID> {

    List<OldPassword> findAllByPassword(String password);

}
