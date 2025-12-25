package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.service.mapper.ClientResponseDtoMapper
import aston.lab.loanrequest.demo.util.TestFixtures
import aston.lab.loanrequest.dto.ClientResponseDto
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
class ClientResponseServiceImplTest() {

    @Mock
    private lateinit var loanRequestRepository: LoanRequestRepository

    @Mock
    private lateinit var clientResponseDtoMapper: ClientResponseDtoMapper

    @InjectMocks
    private lateinit var clientService: ClientResponseServiceImpl

    val loanRequest = TestFixtures.loanRequest()

    @Nested
    inner class GetClientById {

        val clientId = loanRequest.clientId

        val clientResponseDto = ClientResponseDto(
            clientName = loanRequest.nameClient,
            inn = loanRequest.innClient,
            ogrn = loanRequest.ogrnClient,
            formOwnership = loanRequest.formOwnership.name,
            okved = loanRequest.okvedClient)


        var loanRequests = listOf((loanRequest))

        @Test
        fun `should return client dto when client exists`() {
            whenever(loanRequestRepository.findByClientId(clientId)).thenReturn(loanRequests)
            whenever(clientResponseDtoMapper.toDto(loanRequests.first())).thenReturn(clientResponseDto)

            val response = clientService.getClientById(clientId)

            assertEquals(clientResponseDto, response)
            verify(loanRequestRepository).findByClientId(clientId)
            verify(clientResponseDtoMapper).toDto(loanRequests.first())
        }

        @Test
        fun `should throw exception when client not found`(){
            whenever(loanRequestRepository.findByClientId(clientId)).thenReturn(listOf())

            assertThrows<IllegalArgumentException> {
                clientService.getClientById(clientId)
            }

            verify(loanRequestRepository).findByClientId(clientId)
            verifyNoInteractions(clientResponseDtoMapper)
        }

    }

}
