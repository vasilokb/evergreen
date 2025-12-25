package aston.lab.loanrequest.demo.it.controller

import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.util.TestFixtures
import aston.lab.loanrequest.dto.ErrorDto
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.persistence.EntityNotFoundException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

class LoanDocumentControllerIT(
    private val mvc: MockMvc,
    private val objMapper: ObjectMapper,
    private val loanRequestRepository: LoanRequestRepository,
) : AbstractIntegrationTest() {

    @Nested
    @DisplayName("Интеграционные тесты для EP 4.5 Просмотр документов по заявке на кредит ЮЛ")
    inner class GetDocument {
        private val url = "/api/v1.0/loanrequest-service/documents/"
        private val loanRequest = TestFixtures.loanRequest().apply { requestId = null }
        private lateinit var savedRequest: LoanRequest

        @BeforeEach
        fun init() {
            loanRequestRepository.deleteAll()
            savedRequest = loanRequestRepository.save(loanRequest)
        }

        @Test
        @DisplayName("Успешное получение документа - 200 Ok")
        fun getDocument_200_Ok() {
            mvc.perform(
                get("${url}${savedRequest.requestId}")
            )
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(
                    header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=request_documents.pdf"
                    )
                )
                .andExpect(header().exists(HttpHeaders.CONTENT_LENGTH))
                .andExpect { result ->
                    val content = result.response.contentAsByteArray
                    assertThat(content).isNotEmpty
                    assertThat(content.size).isGreaterThan(0)
                }
        }

        @ParameterizedTest
        @ValueSource(
            strings = [
                "invalid-UUID",
                "null",
                "123456789",
                "111-222-333-444",
                "!=-&?",
            ]
        )
        @DisplayName("Ошибка при запросе с невалидным UUID - 400 BadRequest")
        fun getDocument_400_BadRequest(pathParam: String) {
            val result = mvc.perform(
                get("${url}${pathParam}")
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isBadRequest)
                .andReturn()

            val response = objMapper.readValue(result.response.contentAsString, ErrorDto::class.java)
            assertNotNull(response)
        }

        @Test
        @DisplayName("Ошибка при запросе с несуществуюшим requestId - 404 Not Found")
        fun getDocument_404_NotFound() {
            val result = mvc.perform(
                get("${url}${UUID.randomUUID()}")
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect { result ->
                    val exception = result.resolvedException
                    assertThat(exception).isInstanceOf(EntityNotFoundException::class.java)
                    assertNotNull(exception)
                }
        }

    }

}
