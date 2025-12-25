package aston.lab.clientserver.data.repository;

import aston.lab.clientserver.data.model.Client;
import aston.lab.clientserver.dto.projection.ManagerClientCount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<Client, UUID> {

    @EntityGraph(value = "Client.fullInfo", type = EntityGraph.EntityGraphType.LOAD)
    Optional<Client> findById(UUID uuid);

    Optional<Client> findByInnAndOgrn(String inn, String ogrn);

    List<Client> findAllById(Iterable<UUID> ids);

    Optional<Client> findByInn(String inn);

    Optional<Client> findByOgrn(String ogrn);

    Page<Client> findAllByIsActive(boolean isActive, Pageable pageable);

    @Query("""
                select c.managerId as manager, count(c.id) as clients \
                from Client c \
                where c.isActive = true and c.managerId in :managerIds \
                group by manager \
                order by clients asc
            """)
    List<ManagerClientCount> findByManagerIdInAndIsActiveTrue(Collection<UUID> managerIds);

    @Query(value = """
            SELECT * FROM client c
            WHERE (:name IS NULL OR LOWER(c.full_name_client) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:inn IS NULL OR CAST(c.inn AS TEXT) LIKE CONCAT('%', :inn, '%'))
              AND (:ogrn IS NULL OR CAST(c.ogrn AS TEXT) LIKE CONCAT('%', :ogrn, '%'))""", nativeQuery = true)
    List<Client> searchClients(@Param("name") String name,
                                         @Param("inn") String inn,
                                         @Param("ogrn") String ogrn);

}
