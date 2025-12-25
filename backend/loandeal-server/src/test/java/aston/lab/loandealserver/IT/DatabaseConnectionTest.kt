package aston.lab.loandealserver.IT

import javax.sql.DataSource
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class DatabaseConnectionTest : AbstractIT() {

    @Autowired private lateinit var dataSource: DataSource

    @Test
    fun `should connect to test container`() {
        val connection = dataSource.connection
        assertTrue(connection.isValid(1))
        assertEquals("PostgreSQL", connection.metaData.databaseProductName)
    }
}
