package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.mapper.NotificationMapper
import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.data.repository.NotificationsRepository
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import aston.lab.notificationsserver.service.TemplateService
import com.fasterxml.jackson.databind.ObjectMapper
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import kotlin.test.Test
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort.Order
import org.springframework.data.domain.Sort.by
import org.springframework.data.jpa.domain.Specification
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NotificationsServiceImplTest {

    private lateinit var service: NotificationsServiceImpl
    private val repository: NotificationsRepository = mockk()
    private val mapper: NotificationMapper = mockk()
    private val objectMapper: ObjectMapper = mockk()
    private val templateService: TemplateService = mockk()

    @BeforeEach
    fun setUp() {
        clearAllMocks()
        service = NotificationsServiceImpl(repository, mapper, objectMapper, templateService)
    }

    @Nested
    @DisplayName("Получение списка нотификаций из бд")
    inner class IndexTest {

        @Test
        fun `test search method correctly transforms pageable and returns mapped result`() {
            val specification = mockk<Specification<Notification>>()
            val pageable = PageRequest.of(1, 20, by("sentTime"))
            val expectedPage = mockk<Page<Notification>>()
            val expectedDto = NotificationsPageResponseDto(0, 0, listOf())

            every { repository.findAll(specification, pageable.withPage(0)) } returns expectedPage
            every { mapper.pageToNotificationsPageResponseDto(expectedPage) } returns expectedDto

            val result = service.search(specification, pageable)

            verify(exactly = 1) { repository.findAll(specification, pageable.withPage(0)) }
            verify(exactly = 1) { mapper.pageToNotificationsPageResponseDto(expectedPage) }
            assertEquals(expectedDto, result)
        }

        @Test
        fun `test search returns empty response when repository returns empty page`() {
            val specification = mockk<Specification<Notification>>()
            val pageable = PageRequest.of(1, 20)
            val emptyPage = mockk<Page<Notification>>()

            every { repository.findAll(specification, pageable.withPage(0)) } returns emptyPage
            every { mapper.pageToNotificationsPageResponseDto(emptyPage) } returns
                    NotificationsPageResponseDto(0, 1, listOf())

            val result = service.search(specification, pageable)

            verify { repository.findAll(specification, pageable.withPage(0)) }
            verify { mapper.pageToNotificationsPageResponseDto(emptyPage) }
            assertEquals(0, result.totalPages)
            assertTrue(result.notifications.isEmpty())
        }

        @Test
        fun `test search handles multiple sort fields`() {
            val specification = mockk<Specification<Notification>>()
            val pageable = PageRequest.of(
                1, 10, by(
                    Order.asc("title"),
                    Order.desc("sentTime")
                )
            )

            val resultPage = mockk<Page<Notification>>()
            val resultDto = NotificationsPageResponseDto(0, 0, listOf())

            every { repository.findAll(specification, pageable.withPage(0)) } returns resultPage
            every { mapper.pageToNotificationsPageResponseDto(resultPage) } returns resultDto

            val actual = service.search(specification, pageable)

            verify { repository.findAll(specification, pageable.withPage(0)) }
            assertEquals(resultDto, actual)
        }
    }
}
