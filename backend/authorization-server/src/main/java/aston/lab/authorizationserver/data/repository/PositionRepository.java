package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Position;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PositionRepository extends JpaRepository<Position, UUID> {

    Optional<Position> findByName(String name);

}
