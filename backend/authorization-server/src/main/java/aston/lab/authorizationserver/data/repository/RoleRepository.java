package aston.lab.authorizationserver.data.repository;

import aston.lab.authorizationserver.data.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface RoleRepository extends JpaRepository<Role, Long> {

    @Query("""
            SELECT r
            FROM Role r
            WHERE r.name = :name AND r.isDeleted = false
            """)
    Optional<Role> findByName(@Param("name") String name);

    Set<Role> findByNameIn(Collection<String> names);

    List<Role> findAllByNameIn(Collection<String> names);

}
