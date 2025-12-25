package aston.lab.loandealserver.data.repository

import aston.lab.loandealserver.data.model.DealLimit
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository interface DealLimitRepository : JpaRepository<DealLimit, UUID>
