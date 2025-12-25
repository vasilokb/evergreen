package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.repository.LoanPledgeRepository
import aston.lab.loanrequest.demo.service.impl.LoanPledgeServiceImpl
import aston.lab.loanrequest.demo.service.mapper.LoanPledgeDtoMapper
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
class LoanPledgeServiceImplTest {

    @Mock
    private lateinit var loanPledgeRepository: LoanPledgeRepository

    @Mock
    private lateinit var loanPledgeDtoMapper: LoanPledgeDtoMapper

    @InjectMocks
    private lateinit var loanPledgeService: LoanPledgeServiceImpl

    @BeforeEach
    fun mockLoanPledgeMapper() {
        for (i: Int in 0..<DictionaryUtil.pledgeEntities.size) {
            lenient().`when`(loanPledgeDtoMapper.toDto(DictionaryUtil.pledgeEntities[i]))
                .thenReturn(DictionaryUtil.expectedPledges[i])
        }

    }

    @Nested
    inner class GetAllPledges {

        @Test
        @DisplayName("Успешное получение списка залогов")
        fun getAllPledges_success() {

            `when`(loanPledgeRepository.findAll()).thenReturn(DictionaryUtil.pledgeEntities)
            val result = loanPledgeService.getAllPledges()
            assertEquals(DictionaryUtil.expectedPledges.size, result.size)
            assertEquals(DictionaryUtil.expectedPledges, result)

        }

    }

    @Nested
    inner class GetPledgeByName {

        @Test
        @DisplayName("Получение залога по name")
        fun getPledgeByName_success() {
            `when`(loanPledgeRepository.findByName("GUARANTEE_OF_FOUNDERS"))
                .thenReturn(Optional.of(DictionaryUtil.pledgeEntities[0]))

            val result = loanPledgeService.getPledgeByName("GUARANTEE_OF_FOUNDERS")

            assertEquals(DictionaryUtil.pledgeEntities[0], result)
        }

        @Test
        @DisplayName("Нет залога с таким именем")
        fun getPledgeByName_invalid() {
            `when`(loanPledgeRepository.findByName("UNKNOWN"))
                .thenReturn(Optional.empty())

            assertThrows<IllegalArgumentException> {
                loanPledgeService.getPledgeByName("UNKNOWN")
            }
        }
    }

}