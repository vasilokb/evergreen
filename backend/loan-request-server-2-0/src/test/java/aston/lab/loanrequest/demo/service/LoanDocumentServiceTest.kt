package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.service.impl.LoanDocumentServiceImpl
import aston.lab.loanrequest.demo.util.DictionaryUtil
import aston.lab.loanrequest.demo.util.MapperUtil
import jakarta.persistence.EntityNotFoundException
import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.springframework.context.MessageSource
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.Optional
import java.util.UUID
import kotlin.test.Test
import org.mockito.Mockito.`when`

@ExtendWith(MockitoExtension::class)
class LoanDocumentServiceTest {

    @Mock
    private lateinit var loanRequestRepository: LoanRequestRepository

    @Mock
    private lateinit var messageSource: MessageSource

    @Mock
    private lateinit var loanDocumentService: LoanDocumentServiceImpl

    private val locale = Locale.getDefault()

    @BeforeEach
    fun init() {
        loanDocumentService = LoanDocumentServiceImpl(
            clientIdLabel = "ID клиента:",
            innLabel = "ИНН:",
            okvedLabel = "ОКВЭД:",
            nameClientLabel = "Наименование клиента:",
            createDateLabel = "Дата создания:",
            statusLabel = "Статус:",
            fontName = "times.ttf",
            fontSize = 12,
            lineSpacing = -15f,
            newLineXOffset = 0f,
            tabReplacement = "    ",
            tab = "\t",
            startX = 100f,
            startY = 750f,
            loanRequestRepository = loanRequestRepository,
            messageSource = messageSource,
            locale = locale
        )
    }

    @Nested
    @DisplayName("Тесты для метода сервиса getDocument")
    inner class GetDocument {
        private val requestId = UUID.randomUUID()
        private var loanRequest = LoanRequest(
            requestId = requestId,
            mainRequestId = MapperUtil.generateMainRequestId(),
            createDate = OffsetDateTime.now(),
            amount = BigDecimal(100000),
            termMonths = 12,
            purpose = DictionaryUtil.purposeEntities[0],
            managerId = UUID.randomUUID(),
            pledge = DictionaryUtil.pledgeEntities[0],
            clientId = UUID.randomUUID(),
            nameClient = "Illia",
            formOwnership = FormOwnership.OOO,
            innClient = "1234567890",
            ogrnClient = "1234567890123",
            okvedClient = "62.01"
        )

        @Test
        @DisplayName("Успешное получение документа")
        fun testGetDocument_Success() {
            `when`(loanRequestRepository.findById(requestId)).thenReturn(Optional.of(loanRequest))

            `when`(messageSource.getMessage("limit.request.title", null, locale))
                .thenReturn("Заявка на рассмотрение лимита финансирования")

            `when`(messageSource.getMessage(
                "limit.request.content",null, locale))
                .thenReturn("""
                    Наименование клиента: ${"$"}{nameClient}
                    Форма собственности: ${"$"}{formOwnership}
                    ИНН: ${"$"}{innClient}
                    ОГРН: ${"$"}{ogrnClient}
                    ОКВЭД: ${"$"}{okvedClient}
                    Цель финансирования: ${"$"}{purpose}
                    Сумма: ${"$"}{amount} рублей
                    Срок: ${"$"}{termMonths} месяцев
                    Дата создания: ${"$"}{createDate}
                    """.trimIndent())

            val result = loanDocumentService.getDocument(requestId)

            assertThat(result)
                .isNotNull
                .isNotEmpty

            val document = Loader.loadPDF(result)
            val pdfText = PDFTextStripper().getText(document)
            document.close()

            assertThat(pdfText)
                .contains("Заявка на рассмотрение лимита финансирования")
                .contains(loanRequest.nameClient)
                .contains(loanRequest.formOwnership.description)
                .contains(loanRequest.innClient)
                .contains(loanRequest.ogrnClient)
                .contains(loanRequest.okvedClient)
                .contains(loanRequest.purpose.description)
                .contains("${loanRequest.amount} рублей")
                .contains("${loanRequest.termMonths} месяцев")
                .contains(loanRequest.createDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))

            verify(loanRequestRepository).findById(requestId)
        }

        @Test
        @DisplayName("Проверка исключения, если данные не найдены")
        fun testGetDocument_NotFound() {
            `when`(loanRequestRepository.findById(requestId)).thenReturn(Optional.empty())

            assertThrows<EntityNotFoundException> {
                loanDocumentService.getDocument(requestId)
            }

            verify(loanRequestRepository).findById(requestId)
        }
    }

}
