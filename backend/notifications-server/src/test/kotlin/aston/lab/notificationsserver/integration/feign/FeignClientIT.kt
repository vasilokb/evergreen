package aston.lab.notificationsserver.integration.feign

import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.dto.request.ClientChannelNotificationRequest
import aston.lab.notificationsserver.dto.response.ClientChannelNotificationResponse
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.equalToJson
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.stubFor
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import com.github.tomakehurst.wiremock.junit5.WireMockExtension
import feign.FeignException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import java.util.UUID



@SpringBootTest
@ActiveProfiles("test")
class FeignClientIT() {

    companion object {
        @JvmStatic
        @RegisterExtension
        val wireMock: WireMockExtension = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .configureStaticDsl(true)
            .build()

        @JvmStatic
        @DynamicPropertySource
        fun configureProperties(registry: DynamicPropertyRegistry) {
            val port = wireMock.port
            registry.add("app.client-service.url") { "http://localhost:$port" }
        }
    }

    val mapper = jacksonObjectMapper()

    @Autowired
    lateinit var client: ClientClient

    @Nested
    @DisplayName("Тесты EP 7.1 для запроса данных для уведомления клиента")
    inner class ClientChannelNotificationTest() {

        val emails = listOf(
            "vasily@pupkin.ru",
            "ggez@win.com",
            "abc@abc.abc",
            "someotheremail@complicated.address.you.to.forget"
        )

        val nums = listOf(
            "+71111111111",
            "+72222222222",
            "+73333333333"
        )

        @Test
        @DisplayName("Успешное получение информации")
        fun getInfoSuccess() {
            val request = request()
            val requestJson = mapper.writeValueAsString(request)
            val response = response(request)
            val responseJson = mapper.writeValueAsString(response)

            stubFor(
                post("/api/v1/channel_notification")
                    .withRequestBody(equalToJson(requestJson.trimIndent()))
                    .willReturn(
                        aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody(responseJson.trimIndent())
                    )
            )
            val result = client.getChannelNotification(request)
            assertEquals(result, response)
        }

        @Test
        @DisplayName("Попробуем схавать 500")
        fun getInfoInternalError() {
            val request = request()
            val requestJson = mapper.writeValueAsString(request)

            stubFor(
                post("/api/v1/channel_notification")
                    .withRequestBody(equalToJson(requestJson.trimIndent()))
                    .willReturn(
                        aResponse()
                            .withStatus(500)
                            .withFixedDelay(2000)
                            .withHeader("Content-Type", "application/json")
                            .withBody("""{"error": "Internal Server Error"}""")
                    )
            )
            val exception = assertThrows(FeignException.InternalServerError::class.java) { client.getChannelNotification(request) }
            assertThat(exception.status()).isEqualTo(500)
            assertThat(exception.contentUTF8()).contains("Internal Server Error")
        }

        fun request(): List<ClientChannelNotificationRequest> {
            return List(3) { ClientChannelNotificationRequest(UUID.randomUUID()) }
        }

        fun response(input: List<ClientChannelNotificationRequest>): List<ClientChannelNotificationResponse> {
            val list = mutableListOf<ClientChannelNotificationResponse>()
            for (i in 0..input.size - 1) {
                list.add(
                    ClientChannelNotificationResponse(
                        input[i].clientId,
                        Channel.EMAIL,
                        emails[i % emails.size],
                    )
                )
            }
            return list
        }
    }
}

