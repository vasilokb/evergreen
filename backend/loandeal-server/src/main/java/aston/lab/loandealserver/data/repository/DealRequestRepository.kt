package aston.lab.loandealserver.data.repository

import aston.lab.loandealserver.data.model.DealRequest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository interface DealRequestRepository : JpaRepository<DealRequest, String>
