package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.demo.service.LoanDocumentService
import aston.lab.loanrequest.demo.service.LoanPledgeService
import aston.lab.loanrequest.demo.service.LoanPurposeService
import aston.lab.loanrequest.demo.service.LoanRequestService
import aston.lab.loanrequest.demo.service.LoanStatusService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc

@WebMvcTest(
    controllers = [
        DictionaryController::class,
        LoanRequestController::class,
        LoanDocumentController::class
    ]
)
@ActiveProfiles("test")
abstract class AbstractMvcTest {

    @Autowired
    protected lateinit var mvc: MockMvc

    @Autowired
    protected lateinit var mapper: ObjectMapper

    @MockitoBean
    protected lateinit var loanPurposeService: LoanPurposeService

    @MockitoBean
    protected lateinit var loanPledgeService: LoanPledgeService

    @MockitoBean
    protected lateinit var loanStatusService: LoanStatusService

    @MockitoBean
    protected lateinit var loanRequestService: LoanRequestService

    @MockitoBean
    protected lateinit var loanDocumentService: LoanDocumentService

}
