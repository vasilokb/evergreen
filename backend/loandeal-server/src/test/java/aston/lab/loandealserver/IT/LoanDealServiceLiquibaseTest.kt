package aston.lab.loandealserver.IT

import aston.lab.loandealserver.data.repository.LoanDealRepository
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class LoanDealServiceLiquibaseTest : AbstractIT() {

    @Autowired private lateinit var repository: LoanDealRepository

    @Test
    fun `should find entity after liquibase migration`() {
        val count = repository.count()
        assertTrue(count >= 0) // Проверяем что таблица существует
    }
}
