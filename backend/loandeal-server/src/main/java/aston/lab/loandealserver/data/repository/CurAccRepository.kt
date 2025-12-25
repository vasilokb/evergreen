package aston.lab.loandealserver.data.repository

import aston.lab.loandealserver.data.model.CurAcc
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository interface CurAccRepository : JpaRepository<CurAcc, String>
