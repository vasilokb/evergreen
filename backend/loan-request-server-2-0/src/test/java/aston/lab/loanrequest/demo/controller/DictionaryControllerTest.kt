package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.demo.it.controller.DictionaryControllerIT
import aston.lab.loanrequest.demo.util.DictionaryUtil
import aston.lab.loanrequest.dto.LoanStatusDto
import aston.lab.loanrequest.dto.PledgeDto
import aston.lab.loanrequest.dto.PurposeDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.client.HttpServerErrorException.InternalServerError


class DictionaryControllerTest() : AbstractMvcTest() {

    companion object {
        val expectedPledges = DictionaryUtil.expectedPledges

        val expectedPurposes = DictionaryUtil.expectedPurposes

        val expectedStatuses = DictionaryUtil.expectedStatuses

        const val PLEDGE_URL: String = "/api/v1.0/loanrequest-service/pledges"

        const val PURPOSE_URL: String = "/api/v1.0/loanrequest-service/purposes"

        const val STATUS_URL: String = "/api/v1.0/loanrequest-service/statuses"
    }

    @Nested
    @DisplayName("Тесты по получению словаря залогов")
    inner class GetPledge() {

        @Test
        @DisplayName("Получение списка залогов - 200 ОК")
        fun getPledge_Ok() {
            Mockito.`when`(loanPledgeService.getAllPledges()).thenReturn(expectedPledges)
            val result = mvc.perform(
                get(PLEDGE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andReturn()
            val response = result.response.contentAsString
            val list: List<PledgeDto> = mapper.readValue(response, Array<PledgeDto>::class.java).asList()
            assertEquals(DictionaryControllerIT.expectedPledges.size, list.size)
            assertEquals(DictionaryControllerIT.expectedPledges, list)
        }

        @Test
        @DisplayName("Получение списка залогов - 500 InternalServerError")
        fun getPledge_InternalError() {
            Mockito.`when`(loanPledgeService.getAllPledges()).thenThrow(InternalServerError::class.java)
            mvc.perform(
                get(PLEDGE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isInternalServerError)
        }

    }

    @Nested
    @DisplayName("Тесты по получению словаря целей")
    inner class GetPurpose() {

        @Test
        @DisplayName("Получение списка целей - 200 ОК")
        fun getPledge_Ok() {
            Mockito.`when`(loanPurposeService.getAllPurposes()).thenReturn(expectedPurposes)
            val result = mvc.perform(
                get(PURPOSE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andReturn()
            val response = result.response.contentAsString
            val list: List<PurposeDto> = mapper.readValue(response, Array<PurposeDto>::class.java).asList()
            assertEquals(DictionaryControllerIT.expectedPurposes.size, list.size)
            assertEquals(DictionaryControllerIT.expectedPurposes, list)
        }

        @Test
        @DisplayName("Получение списка залогов - 500 InternalServerError")
        fun getPurpose_InternalError() {
            Mockito.`when`(loanPurposeService.getAllPurposes()).thenThrow(InternalServerError::class.java)
            mvc.perform(
                get(PURPOSE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isInternalServerError)
        }

    }

    @Nested
    @DisplayName("Тесты по получению словаря статус")
    inner class GetStatus() {

        @Test
        @DisplayName("Тест получения словаря cтатусов - 200 ОК")
        fun getAllStatuses_test() {
            Mockito.`when`(loanStatusService.getAllStatusDtos()).thenReturn(expectedStatuses)
            val result = mvc.perform(
                get(STATUS_URL)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andReturn()
            val response = result.response.contentAsString
            val list: List<LoanStatusDto> = mapper.readValue(response, Array<LoanStatusDto>::class.java).asList()
            assertEquals(DictionaryControllerIT.expectedStatuses.size, list.size)
            assertEquals(DictionaryControllerIT.expectedStatuses, list)
        }

        @ParameterizedTest
        @ValueSource(ints = [1, 2, 3, 4, 5, 6, 7, 8, 9])
        @DisplayName("Тест получения статуса по id - 200 ОК")
        fun getStatusById_test(id: Int) {
            Mockito.`when`(loanStatusService.getStatusDtoById(id)).thenReturn(expectedStatuses[id - 1])
            val result = mvc.perform(
                get(STATUS_URL).param("statusId", id.toString())
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andReturn()
            val response = result.response.contentAsString
            val list: List<LoanStatusDto> = mapper.readValue(response, Array<LoanStatusDto>::class.java).asList()
            assertEquals(DictionaryControllerIT.expectedStatuses[id - 1], list[0])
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
            Mockito.`when`(loanStatusService.getStatusDtoById(any())).thenThrow(NoSuchElementException::class.java)
            mvc.perform(
                get(STATUS_URL).param("statusId", "10")
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isNotFound)
        }

        @Test
        @DisplayName("Ошибка сервера - 500 Internal Server Error")
        fun getStatusById_testInternalServerError() {
            Mockito.`when`(loanStatusService.getAllStatusDtos()).thenThrow(InternalServerError::class.java)
            mvc.perform(
                get(STATUS_URL)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isInternalServerError)
        }
    }
}