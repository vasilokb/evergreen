package aston.lab.notificationsserver.controller

import aston.lab.notificationsserver.controller.impl.NotificationsControllerImpl
import aston.lab.notificationsserver.dto.response.NotificationResponseDto
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import aston.lab.notificationsserver.exception.handler.GlobalExceptionHandler
import aston.lab.notificationsserver.service.NotificationsService
import aston.lab.notificationsserver.utils.notificationResponseDtoInit
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import kotlin.test.Test
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

@Import(GlobalExceptionHandler::class)
class NotificationsControllerTest {

    private var service: NotificationsService = mockk<NotificationsService>()
    lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(NotificationsControllerImpl(service))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    private val url = "/api/v1/notifications/index"
    private val token = """Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJPbmxpbmUgSldUIEJ1aWxkZXIiLC
        |JpYXQiOjE3NDMxNTQzNTAsImV4cCI6MTc3NDY5MDM1MCwiYXVkIjoid3d3LmV4YW1wbGUuY29tIiwic3ViIjoic29tZWlkIiwic2
        |NvcGUiOiJhZG1pbiJ9.--Kq-NYCt6tkR_JmWVTx9G2VqcyEnLcUvaMT63xrLFs""".trimMargin().replace("\n", "")

    @Nested
    @DisplayName("NotificationsController unit tests index method")
    inner class IndexTest {

        @Test
        fun `no filters, default sorting sentTime asc, return ok`() {

            val notifications = listOf(notificationResponseDtoInit())
            val response = NotificationsPageResponseDto(1, 1, notifications)

            every { service.search(any(), any()) }.returns(response)

            mockMvc.perform(
                MockMvcRequestBuilders.get(url)
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isOk,
                content().contentType(MediaType.APPLICATION_JSON),
                jsonPath("$.currentPage").value(response.currentPage),
                jsonPath("$.totalPages").value(response.totalPages),
                jsonPath("$.notifications[0].recipient").value(notifications[0].recipient)
            ).andDo(MockMvcResultHandlers.print())

        }

        @Test
        fun `no filters, default sorting sentTime asc, return no content`() {

            val emptyList = emptyList<NotificationResponseDto>()
            val result = NotificationsPageResponseDto(1, 1, emptyList)

            every { service.search(any(), any()) }.returns(result)

            mockMvc.perform(
                MockMvcRequestBuilders
                    .get(url)
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpect(status().isNoContent).andDo(MockMvcResultHandlers.print())
        }

        @Test
        fun `role check throws 403`() {

            val token = """eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJPbmxpbmUgSldUIEJ1aWxkZXIiLCJp
                |YXQiOjE3NDMxNTQzNTAsImV4cCI6MTc3NDY5MDM1MCwiYXVkIjoid3d3LmV4YW1wbGUuY29tIiwic3ViIjoic29tZWlkI
                |iwic2NvcGUiOiJjbGllbnQifQ.8cDrkQxkrA7Y6bKEUzj6zkRaRBCAxzw021WfRv_ULJk"""
                .trimMargin().replace("\n", "")

            mockMvc.get(url) {
                contentType = MediaType.APPLICATION_JSON
                header("Authorization", token)
            }
                .andExpectAll {
                    status { isForbidden() }
                }
        }

        @Test
        fun `role check wrong token throws 401 `() {

            mockMvc.get(url) {
                contentType = MediaType.APPLICATION_JSON
                header("Authorization", "Bearer ")
            }
                .andExpect { status { isUnauthorized() } }
        }

        @Test
        fun `role check has no token throws 401`() {

            mockMvc.get(url) {
                contentType = MediaType.APPLICATION_JSON
                header("Authorization", "")
            }
                .andExpectAll {
                    status { isUnauthorized() }
                }
        }

        @Test
        fun `filtered by email, default sorting asc, return ok`() {
            val notifications = List(6) { notificationResponseDtoInit(it) }
            val response = NotificationsPageResponseDto(1, 1, listOf(notifications[1]))

            every { service.search(any(), any()) }.returns(response)

            mockMvc.perform(
                MockMvcRequestBuilders
                    .get(url)
                    .header("Authorization", token)
                    .param("email", notifications[1].recipient)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isOk,
                content().contentType(MediaType.APPLICATION_JSON),
                jsonPath("$.currentPage").value(response.currentPage),
                jsonPath("$.totalPages").value(response.totalPages),
                jsonPath("$.notifications[0].recipient").value(notifications[1].recipient)
            ).andDo(MockMvcResultHandlers.print())
        }

        @Test
        fun `filtered by email, templateName, default sorting asc, return ok`() {
            val notifications = List(6) { notificationResponseDtoInit(it) }
            val response = NotificationsPageResponseDto(
                1, 1,
                listOf(notifications[1], notifications[5])
            )

            every { service.search(any(), any()) }.returns(response)

            mockMvc.perform(
                MockMvcRequestBuilders
                    .get(url)
                    .header("Authorization", token)
                    .param("email", notifications[1].recipient)
                    .param("templateName", notifications[5].recipient)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isOk,
                content().contentType(MediaType.APPLICATION_JSON),
                jsonPath("$.currentPage").value(response.currentPage),
                jsonPath("$.totalPages").value(response.totalPages),
                jsonPath("$.notifications[0].recipient").value(notifications[1].recipient),
                jsonPath("$.notifications[1].recipient").value(notifications[5].recipient)
            ).andDo(MockMvcResultHandlers.print())
        }

        @Test
        fun `no filters, sorting by email asc, return ok`() {
            val notifications = mutableListOf<NotificationResponseDto>()
            for (i in 0..5) {
                if (i % 2 == 0) notifications.add(notificationResponseDtoInit(2))
                else notifications.add(notificationResponseDtoInit(1))
            }

            val response = NotificationsPageResponseDto(
                1, 1,
                listOf(
                    notifications[1], notifications[3], notifications[5],
                    notifications[0], notifications[2], notifications[4]
                )
            )

            every { service.search(any(), any()) }.returns(response)

            mockMvc.perform(
                MockMvcRequestBuilders
                    .get(url)
                    .header("Authorization", token)
                    .param("sort", "email")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpectAll(
                status().isOk,
                content().contentType(MediaType.APPLICATION_JSON),
                jsonPath("$.currentPage").value(response.currentPage),
                jsonPath("$.totalPages").value(response.totalPages),
                jsonPath("$.notifications[0].recipient").value(notifications[1].recipient),
                jsonPath("$.notifications[1].recipient").value(notifications[3].recipient),
                jsonPath("$.notifications[2].recipient").value(notifications[5].recipient),
                jsonPath("$.notifications[3].recipient").value(notifications[0].recipient),
                jsonPath("$.notifications[4].recipient").value(notifications[2].recipient),
                jsonPath("$.notifications[5].recipient").value(notifications[4].recipient)
            ).andDo(MockMvcResultHandlers.print())
        }
    }
}
