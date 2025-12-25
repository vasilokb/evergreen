package aston.lab.loanrequest.demo.it.controller

import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.util.DictionaryUtil
import aston.lab.loanrequest.dto.LoanStatusDto
import aston.lab.loanrequest.dto.PledgeDto
import aston.lab.loanrequest.dto.PurposeDto
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class DictionaryControllerIT(
    private val mvc: MockMvc,
    private val mapper: ObjectMapper,
) : AbstractIntegrationTest() {

    companion object {
        val expectedPledges = DictionaryUtil.expectedPledges

        val expectedPurposes = DictionaryUtil.expectedPurposes

        val expectedStatuses = DictionaryUtil.expectedStatuses

        const val PLEDGE_URL: String = "/api/v1.0/loanrequest-service/pledges"

        const val PURPOSE_URL: String = "/api/v1.0/loanrequest-service/purposes"

        const val STATUS_URL: String = "/api/v1.0/loanrequest-service/statuses"
    }

    @Test
    @DisplayName("Тест получения словаря поручителей")
    fun getAllPledges_test() {
        val result = mvc.perform(
            get(PLEDGE_URL)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andReturn()
        val response = result.response.contentAsString
        val list: List<PledgeDto> = mapper.readValue(response, Array<PledgeDto>::class.java).asList()
        assertEquals(expectedPledges.size, list.size)
        assertEquals(expectedPledges, list)
    }


    @Test
    @DisplayName("Тест получения словаря целей")
    fun getAllPurposes_test() {
        val result = mvc.perform(
            get(PURPOSE_URL)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andReturn()
        val response = result.response.contentAsString
        val list: List<PurposeDto> = mapper.readValue(response, Array<PurposeDto>::class.java).asList()
        assertEquals(expectedPurposes.size, list.size)
        assertEquals(expectedPurposes, list)
    }

    @Test
    @DisplayName("Тест получения словаря cтатусов")
    fun getAllStatuses_test() {
        val result = mvc.perform(
            get(STATUS_URL)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andReturn()
        val response = result.response.contentAsString
        val list: List<LoanStatusDto> = mapper.readValue(response, Array<LoanStatusDto>::class.java).asList()
        assertEquals(expectedStatuses.size, list.size)
        assertEquals(expectedStatuses, list)
    }

    @ParameterizedTest
    @ValueSource(ints = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10])
    @DisplayName("Тест получения статуса по id")
    fun getStatusById_test(id: Int) {
        val result = mvc.perform(
            get(STATUS_URL).param("statusId", id.toString())
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andReturn()
        val response = result.response.contentAsString
        val list: List<LoanStatusDto> = mapper.readValue(response, Array<LoanStatusDto>::class.java).asList()
        assertEquals(expectedStatuses[id - 1], list[0])
    }

    @Test
    @DisplayName("Тест получения статуса по id - invalid id (400 BadRequest)")
    fun getStatusById_testInvalidId() {
        mvc.perform(
            get(STATUS_URL).param("statusId", "invalid")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    @DisplayName("Тест получения статуса по id - invalid id (404 NotFound)")
    fun getStatusById_testNotFound() {
        mvc.perform(
            get(STATUS_URL).param("statusId", "11")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isNotFound)
    }
}