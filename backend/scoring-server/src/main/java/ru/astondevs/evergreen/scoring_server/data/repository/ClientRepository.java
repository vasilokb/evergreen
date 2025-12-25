package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findClientByInnAndOgrn(String inn, String ogrn);
    List<Client> findByIsActiveTrue();

}
