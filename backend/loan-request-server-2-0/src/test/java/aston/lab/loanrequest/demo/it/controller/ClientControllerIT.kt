package aston.lab.loanrequest.demo.it.controller

import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.util.TestFixtures
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

class ClientControllerIT(
    private val mvc: MockMvc,
    private val loanRequestRepository: LoanRequestRepository
) : AbstractIntegrationTest() {

    private val loanRequest = TestFixtures.loanRequest()

    @BeforeEach
    fun init() {
        loanRequest.requestId = null
        loanRequestRepository.save(loanRequest)
    }

    @AfterEach
    fun clean() {
        loanRequestRepository.deleteAll()
    }

    @Nested
    inner class GetClient() {

        val url = "/api/v1.0/loanrequest-service/autofill"

        @Test
        fun `should return ClientResponseDto 200 ok when clientId exists in repository`() {
            mvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .param("clientId", loanRequest.clientId.toString())
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.clientName").value(loanRequest.nameClient))
                .andExpect(jsonPath("$.inn").value(loanRequest.innClient))
                .andExpect(jsonPath("$.ogrn").value(loanRequest.ogrnClient))
                .andExpect(jsonPath("$.formOwnership").value(loanRequest.formOwnership.name))
                .andExpect(jsonPath("$.okved").value(loanRequest.okvedClient))
        }

        @Test
        fun `should throw exception Bad Request when clientId not exists in repository`(){
            mvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .param("clientId", UUID.randomUUID().toString())
            )
                .andExpect(status().isBadRequest)
                .andExpect(jsonPath("$.message")
                    .value("Некорректный запрос. Проверьте параметры."))
        }

        @Test
        fun `should throw exception Bad Request when clientId Bad Request`(){
            mvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .param("clientId", "invalid")
            )
                .andExpect(status().isBadRequest)
                .andExpect(jsonPath("$.message")
                    .value("Некорректный запрос. Проверьте параметры."))
        }

    }

}
