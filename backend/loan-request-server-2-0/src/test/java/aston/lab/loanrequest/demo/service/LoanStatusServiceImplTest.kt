package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.service.impl.LoanStatusServiceImpl
import aston.lab.loanrequest.demo.service.mapper.LoanStatusDtoMapper
import aston.lab.loanrequest.demo.util.DictionaryUtil
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.lenient
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class LoanStatusServiceImplTest {


    @Mock
    private lateinit var loanStatusRepository: LoanStatusRepository

    @Mock
    private lateinit var loanStatusDtoMapper: LoanStatusDtoMapper

    @InjectMocks
    private lateinit var loanStatusService: LoanStatusServiceImpl

    @BeforeEach
    fun mockLoanPledgeMapper() {
        for (i: Int in 0..<DictionaryUtil.statusEntities.size) {
            lenient().`when`(loanStatusDtoMapper.toDto(DictionaryUtil.statusEntities[i]))
                .thenReturn(DictionaryUtil.expectedStatuses[i])
        }

    }

    @Nested
    inner class GetAllStatuses {

        @Test
        @DisplayName("Успешное получение списка залогов")
        fun getAllPledges_success() {

            `when`(loanStatusRepository.findAll()).thenReturn(DictionaryUtil.statusEntities)
            val result = loanStatusService.getAllStatusDtos()
            assertEquals(DictionaryUtil.expectedStatuses.size, result.size)
            assertEquals(DictionaryUtil.expectedStatuses, result)

        }

    }

    @Nested
    inner class GetStatusById {

        @Test
        @DisplayName("Получение статуса по id")
        fun getStatusById_success() {

            `when`(loanStatusRepository.findById(1)).thenReturn(Optional.of(DictionaryUtil.statusEntities[0]))
            val result = loanStatusService.getStatusDtoById(1)
            assertEquals(DictionaryUtil.expectedStatuses[0], result)
        }

        @Test
        @DisplayName("id не найден")
        fun getStatusById_failure() {
            `when`(loanStatusRepository.findById(1)).thenReturn(Optional.empty())
            assertThrows<NoSuchElementException> { loanStatusService.getStatusDtoById(1) }
        }
    }

    @Nested
    inner class GetStatusByName {

        @Test
        @DisplayName("Получение статуса по name")
        fun getStatusByName_success() {
            `when`(loanStatusRepository.findByName("DRAFT"))
                .thenReturn(Optional.of(DictionaryUtil.statusEntities[0]))
            val result = loanStatusService.getStatusByName("DRAFT")
            assertEquals(DictionaryUtil.statusEntities[0], result)
        }

        @Test
        @DisplayName("Нет статуса с таким именем")
        fun getStatusByName_invalid() {
            `when`(loanStatusRepository.findByName("DRAFT")).thenReturn(Optional.empty())
            assertThrows<IllegalArgumentException> { loanStatusService.getStatusByName("DRAFT") }
        }

    }
}