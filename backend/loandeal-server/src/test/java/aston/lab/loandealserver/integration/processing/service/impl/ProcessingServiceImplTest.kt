package aston.lab.loandealserver.integration.processing.service.impl

import aston.lab.loandealserver.integration.processing.dto.request.SubRequestIdDto
import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto
import aston.lab.loandealserver.integration.processing.feign.ProcessingFeignClient
import com.github.dockerjava.api.exception.NotFoundException
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq

@ExtendWith(MockitoExtension::class)
class ProcessingServiceImplTest {

    @Mock private lateinit var processingFeignClient: ProcessingFeignClient

    @InjectMocks private lateinit var processingService: ProcessingServiceImpl

    @Nested
    @DisplayName("Тесты для EP 6.12 Получение e-mail через оркестратор для Kafka")
    inner class GetChannelNotificationClient {

        private val subRequestId = "111000001000_3"

        private val subRequestIdDto = SubRequestIdDto(subRequestId)

        private val channelNotificationDto =
            ChannelNotificationDto(
                clientId = UUID.randomUUID(),
                recipient = "ivanov@test.ru",
                phoneNumber = "79876543210"
            )

        @Test
        fun `should return data when feign client succeeds`() {
            `when`(
                    processingFeignClient.retrieveClientContactDetailsBySubRequest(
                        eq(subRequestIdDto),
                        any()
                    )
                )
                .thenReturn(channelNotificationDto)

            val result = processingService.getChannelNotificationClient(subRequestId)

            assertEquals(channelNotificationDto.recipient, result.recipient)
            assertEquals(channelNotificationDto.phoneNumber, result.phoneNumber)
            assertEquals(channelNotificationDto.clientId, result.clientId)
        }

        @Test
        fun `should throw exception when feign client returns 404`() {
            `when`(
                    processingFeignClient.retrieveClientContactDetailsBySubRequest(
                        eq(subRequestIdDto),
                        any()
                    )
                )
                .doThrow(NotFoundException("Not Found"))

            assertThrows<NotFoundException> {
                processingService.getChannelNotificationClient(subRequestId)
            }
        }

        @Test
        fun `should throw exception when feign client returns error`() {
            doThrow(RuntimeException("Feign Client Error: 500 Internal Server Error"))
                .`when`(processingFeignClient)
                .retrieveClientContactDetailsBySubRequest(eq(subRequestIdDto), any())

            val exception =
                assertThrows<RuntimeException> {
                    processingService.getChannelNotificationClient(subRequestId)
                }

            assertEquals("Feign Client Error: 500 Internal Server Error", exception.message)
        }
    }
}
