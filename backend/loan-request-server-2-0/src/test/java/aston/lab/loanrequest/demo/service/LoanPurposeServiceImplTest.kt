package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.repository.LoanPurposeRepository
import aston.lab.loanrequest.demo.service.impl.LoanPurposeServiceImpl
import aston.lab.loanrequest.demo.service.mapper.LoanPurposeDtoMapper
import aston.lab.loanrequest.demo.util.DictionaryUtil
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertEquals

import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.lenient
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class LoanPurposeServiceImplTest {

    @Mock
    private lateinit var loanPurposeRepository: LoanPurposeRepository

    @Mock
    private lateinit var loanPurposeDtoMapper: LoanPurposeDtoMapper

    @InjectMocks
    private lateinit var loanPurposeService: LoanPurposeServiceImpl

    @BeforeEach
    fun mockLoanPurposeMapper() {
        for (i: Int in 0..<DictionaryUtil.purposeEntities.size) {
            lenient().`when`(loanPurposeDtoMapper.toDto(DictionaryUtil.purposeEntities[i]))
                .thenReturn(DictionaryUtil.expectedPurposes[i])
        }
    }

    @Nested
    inner class GetAllPurposes {

        @Test
        @DisplayName("Успешное получение списка целей кредита")
        fun getAllPurposes_success() {
            `when`(loanPurposeRepository.findAll())
                .thenReturn(DictionaryUtil.purposeEntities)

            val result = loanPurposeService.getAllPurposes()

            assertEquals(DictionaryUtil.expectedPurposes.size, result.size)
            assertEquals(DictionaryUtil.expectedPurposes, result)
        }
    }

    @Nested
    inner class GetPurposeByName {

        @Test
        @DisplayName("Получение цели кредита по name")
        fun getPurposeByName_success() {
            `when`(loanPurposeRepository.findByName("MORTGAGE"))
                .thenReturn(Optional.of(DictionaryUtil.purposeEntities[0]))

            val result = loanPurposeService.getPurposeByName("MORTGAGE")

            assertEquals(DictionaryUtil.purposeEntities[0], result)
        }

        @Test
        @DisplayName("Нет цели с таким именем")
        fun getPurposeByName_invalid() {
            `when`(loanPurposeRepository.findByName("UNKNOWN"))
                .thenReturn(Optional.empty())

            assertThrows<IllegalArgumentException> {
                loanPurposeService.getPurposeByName("UNKNOWN")
            }
        }
    }
}