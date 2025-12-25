package aston.lab.loandealserver.IT.controller

import aston.lab.loandealserver.IT.AbstractIT
import aston.lab.loandealserver.data.constant.AgreementStatus.NOT_AGREED
import aston.lab.loandealserver.data.constant.FormOwnership.OOO
import aston.lab.loandealserver.data.constant.FormOwnership.SP
import aston.lab.loandealserver.data.constant.Purpose.BUSINESS_EXPANSION
import aston.lab.loandealserver.data.constant.Status.CLOSED
import aston.lab.loandealserver.data.constant.Status.ISSUED
import aston.lab.loandealserver.data.model.CurAcc
import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.data.repository.CurAccRepository
import aston.lab.loandealserver.data.repository.DealLimitRepository
import aston.lab.loandealserver.data.repository.DealRequestRepository
import aston.lab.loandealserver.data.repository.LoanDealRepository
import aston.lab.loandealserver.dto.CheckDealsExistenceResponseDto
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class LoanDealControllerIT : AbstractIT() {

    companion object {
        const val URL = "/api/v1.0/loandeal-service"
    }

    @Autowired private lateinit var loanDealRepository: LoanDealRepository

    @Autowired private lateinit var dealRequestRepository: DealRequestRepository

    @Autowired private lateinit var dealLimitRepository: DealLimitRepository

    @Autowired private lateinit var curAccRepository: CurAccRepository

    /**
     * Очищаем БД в тест-контейнере в рамках тестовой транзакции. Создаём testLoanDeal - сущность с
     * полями для проверок.
     *
     * @param count Количество дополнительных сущностей, создаваемых в БД. По умолчанию 1.
     */
    fun setUp(count: Int = 1) {

        val testLoanDeal =
            LoanDeal(
                null,
                dealRequest =
                    DealRequest(
                        "111000000000_1",
                        111000000000,
                        BigDecimal.valueOf(8000000.00), // takenAmount
                        BUSINESS_EXPANSION,
                        "Тестовый клиент", // nameClient
                        "1111111111", // innClient
                        OOO,
                        "1234567890123",
                        "62.01"
                    ),
                dealLimit =
                    DealLimit(
                        UUID.fromString("00000000-0000-0000-1111-000000000000"),
                        BigDecimal.valueOf(55555500.00), // approvedAmount
                        BigDecimal.valueOf(99.00), // approvedRate
                        24,
                        BigDecimal.valueOf(33333300.00) // remainingAmount
                    ),
                curAcc =
                    CurAcc(
                        "40000000000000000000",
                        "ПАО EverGreen",
                        "100000001",
                        "200000001",
                        "EVG1"
                    ),
                "TST-0000-0000-001", // creditNumber
                OffsetDateTime.of(2000, 1, 1, 1, 2, 0, 0, ZoneOffset.UTC),
                OffsetDateTime.of(2001, 1, 1, 1, 2, 0, 0, ZoneOffset.UTC),
                10, // termTranche
                null.toString(),
                ISSUED, // status
                UUID.fromString("00000000-0000-0000-2222-000000000000"),
                true, // agreement
                NOT_AGREED, // agreementStatus
                null.toString(),
                UUID.randomUUID()
            )
        loanDealRepository.deleteAll()
        testLoanDeal.dealLimit?.let { dealLimitRepository.saveAndFlush(it) }
        testLoanDeal.dealRequest?.let { dealRequestRepository.saveAndFlush(it) }
        testLoanDeal.curAcc?.let { curAccRepository.saveAndFlush(it) }
        loanDealRepository.saveAndFlush(testLoanDeal)

        val dealRequests = mutableListOf<DealRequest>()
        val dealLimits = mutableListOf<DealLimit>()
        val loanDeals = mutableListOf<LoanDeal>()

        for (i in 1..count) {
            val mainRequestId = 112000000000 + i
            val dealRequest =
                DealRequest(
                    "${mainRequestId}_1",
                    mainRequestId,
                    BigDecimal.valueOf(9000000.00), // takenAmount
                    BUSINESS_EXPANSION,
                    "Тестовый клиент $i", // nameClient
                    "2111111${100 + i}", // innClient
                    SP,
                    "2345678901${100 + i}",
                    "62.02"
                )
            val dealLimit =
                DealLimit(
                    UUID.fromString("00000000-0000-0000-2222-000000000${100 + i}"),
                    BigDecimal.valueOf(66666600.00), // approvedAmount
                    BigDecimal.valueOf(88.00), // approvedRate
                    36,
                    BigDecimal.valueOf(44444400.00) // remainingAmount
                )
            val testLoanDeal2 =
                testLoanDeal.copy(
                    dealId = null,
                    creditNumber = "TST-0000-0000-${100 + i}",
                    termTranche = 11,
                    status = CLOSED,
                    agreement = false,
                    agreementStatus = null,
                    createDate = OffsetDateTime.of(2000, 1, 1, 1, 4, 0, 0, ZoneOffset.UTC),
                    dealRequest = dealRequest,
                    dealLimit = dealLimit,
                )
            dealRequests.add(dealRequest)
            dealLimits.add(dealLimit)
            loanDeals.add(testLoanDeal2)
        }
        dealRequestRepository.saveAllAndFlush(dealRequests)
        dealLimitRepository.saveAllAndFlush(dealLimits)
        loanDealRepository.saveAllAndFlush(loanDeals)
    }

    @Nested
    @DisplayName("EP 6,7 Реестр кредитных сделок и использование фильтрации")
    inner class GetLoanDealsWithFilterAndPagination {

        private val path = "$URL/deals"

        @ParameterizedTest
        @ValueSource(
            strings =
                [
                    "creditNumber=TST-0000-0000-001",
                    "nameClient=Тестовый клиент",
                    "innClient=1111111111",
                    "approvedAmount=55555500.00",
                    "takenAmount=8000000.00",
                    "approvedRate=99.00",
                    "termTranche=10",
                    "createDateFrom=2000-01-01T01:01:00Z&createDateTo=2000-01-01T01:03:00Z",
                    "remainingAmount=33333300.00",
                    "status=ISSUED",
                    "agreement=true",
                    "agreementStatus=NOT_AGREED",
                ]
        )
        @DisplayName("Проверка успешной фильтрации по одиночным параметрам")
        fun `GetLoanDealsWithFilterAndPagination should return OK when FILTER arguments valid`(
            params: String
        ) {

            setUp()
            mockMvc
                .perform(get("$path?$params").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk)
                // Параметрам фильтрации соответствует строго одна сущность
                .andExpect(jsonPath("$.data.length()").value(1))
        }

        @ParameterizedTest
        @ValueSource(
            strings =
                [
                    "page=7", // По умолчанию 20 записей на одной странице. Запрашиваем седьмую
                    // страницу.
                    "pageSize=40&page=4", // 40 записей на одной странице. Запрашиваем четвертую
                    // страницу.
                    "pageSize=60&page=3", // 60 записей на одной странице. Запрашиваем третью
                    // страницу.
                ]
        )
        @DisplayName("Проверка работы пагинации")
        fun `GetLoanDealsWithFilterAndPagination should return OK when PAGE arguments valid`(
            params: String
        ) {

            setUp(125) // Создаем 125 дополнительных сущностей. Итого 126.
            mockMvc
                .perform(get("$path?$params").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.totalItems").value(126))
                // На последней странице каждый раз ожидаем 6 записей:
                .andExpect(jsonPath("$.data.length()").value(6))
        }

        @ParameterizedTest
        @ValueSource(
            strings =
                [
                    "sortDirection=asc", // Сортировка по имени клиента. По убыванию (default)
                    "sortBy=createDate&sortDirection=asc", // Сортировка по имени клиента. По
                    // убыванию (указано явно)
                ]
        )
        @DisplayName("Проверка сортировки по createDate с возрастанием")
        fun `GetLoanDealsWithFilterAndPagination should return OK when sortDirection and createDate valid`(
            params: String
        ) {

            setUp()
            mockMvc
                .perform(
                    get("$path?$params") // createDate по умолчанию
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.data[0].createDate").value("2000-01-01T01:02:00Z"))
        }

        @Test
        @DisplayName("Проверка сортировки по creditNumber с возрастанием")
        fun `GetLoanDealsWithFilterAndPagination should return OK when sortDirection and creditNumber valid`() {

            setUp()
            mockMvc
                .perform(
                    get("$path?sortBy=creditNumber&sortDirection=asc")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.data[0].creditNumber").value("TST-0000-0000-001"))
        }

        @ParameterizedTest
        @ValueSource(
            strings =
                [
                    "sortBy=nameClient", // Сортировка по имени клиента. По убыванию (default)
                    "sortBy=nameClient&sortDirection=desc", // Сортировка по имени клиента. По
                    // убыванию (указано явно)
                ]
        )
        @DisplayName("Проверка сортировки по nameClient с убыванием")
        fun `GetLoanDealsWithFilterAndPagination should return OK when sortDirection and nameClient valid`(
            params: String
        ) {

            setUp()
            mockMvc
                .perform(get("$path?$params").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.data[0].nameClient").value("Тестовый клиент 1"))
        }

        @ParameterizedTest
        @ValueSource(
            strings =
                [
                    "sortBy=innClient", // Сортировка по ИНН клиента. По убыванию (default)
                    "sortBy=innClient&sortDirection=desc", // Сортировка по ИНН клиента. По убыванию
                    // (указано явно)
                ]
        )
        @DisplayName("Проверка сортировки по innClient с убыванием")
        fun `GetLoanDealsWithFilterAndPagination should return OK when sortDirection and innClient valid`(
            params: String
        ) {

            setUp()
            mockMvc
                .perform(
                    get("$path?$params") // Убывание по умолчанию
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.data[0].innClient").value("2111111101"))
        }

        @Test
        @DisplayName("По заданным критериям сделок не найдено")
        fun `GetLoanDealsWithFilterAndPagination should return OK and message when LoanDeals not found`() {

            setUp()
            mockMvc
                .perform(
                    get("$path?nameClient=Несуществующий").contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk)
                .andExpect(
                    jsonPath("$.message").value("Нет кредитных сделок по заданным критериям")
                )
        }
    }

    @Nested
    @DisplayName("EP 9.3.5 Проверка наличия активных сделок для закрытия расчетного счета")
    inner class CheckDealsExistence {

        @Test
        @DisplayName("Получение положительного ответа")
        fun checkDealsExistenceTrue() {
            val expected = CheckDealsExistenceResponseDto(true)
            mockMvc
                .perform(
                    get(
                        "/api/v1.0/loandeal-service/550e8400-e29b-41d4-a716-446655440012/active-deals"
                    )
                )
                .andExpect(status().isOk)
                .andExpect(content().json(objectMapper.writeValueAsString(expected)))
        }

        @Test
        @DisplayName("Получение отрицательного ответа")
        fun checkDealsExistenceFalse() {
            val expected = CheckDealsExistenceResponseDto(false)
            mockMvc
                .perform(
                    get(
                        "/api/v1.0/loandeal-service/d153e353-2a32-4763-b930-b27fbc980da5/active-deals"
                    )
                )
                .andExpect(status().isOk)
                .andExpect(content().json(objectMapper.writeValueAsString(expected)))
        }
    }
}
