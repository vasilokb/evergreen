package aston.lab.notificationsserver.handler

import aston.lab.notificationsserver.exception.UnauthorizedException
import aston.lab.notificationsserver.exception.UserRoleException
import aston.lab.notificationsserver.exception.handler.GlobalExceptionHandler
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlin.test.Test
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.core.MethodParameter

class GlobalExceptionHandlerTest {

    private val handler = GlobalExceptionHandler()

    @Test
    fun `should handle UserRoleException with 403 Forbidden`() {
        val ex = UserRoleException("Access denied")
        val response = handler.handlerUserRoleException(ex)

        assertEquals(403, response.statusCode.value())
        assertEquals("FORBIDDEN", response.body?.status)
        assertEquals("Access denied", response.body?.message)
    }

    @Test
    fun `should handle UnauthorizedException with 401 Unauthorized`() {
        val ex = UnauthorizedException("No token")
        val response = handler.handlerUnauthorizedException(ex)

        assertEquals(401, response.statusCode.value())
        assertEquals("UNAUTHORIZED", response.body?.status)
        assertEquals("No token", response.body?.message)
    }

    @Test
    fun `should handle MissingRequestHeaderException with 400 Bad Request`() {
        val mockParam = mockk<MethodParameter>(relaxed = true)
        val ex = MissingRequestHeaderException("Authorization", mockParam)
        val response = handler.handleMissingRequestHeaderException(ex)

        assertEquals(400, response.statusCode.value())
        assertEquals("BAD_REQUEST", response.body?.status)
        assert(response.body?.message?.contains("Authorization") == true)
    }

    @Test
    fun `should handle generic Exception with 500 Internal Server Error`() {
        val ex = Exception("Unexpected")
        val response = handler.handleUncaughtException(ex)

        assertEquals(500, response.statusCode.value())
        assertEquals("INTERNAL_SERVER_ERROR", response.body?.status)
        assertEquals("Unexpected", response.body?.message)
    }
}
