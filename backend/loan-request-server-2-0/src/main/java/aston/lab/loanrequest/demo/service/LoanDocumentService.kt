package aston.lab.loanrequest.demo.service

import java.util.UUID
import aston.lab.loanrequest.demo.data.model.LoanRequest

interface LoanDocumentService {

    fun getDocument(requestId: UUID) : ByteArray

    fun generateLoanRequestProfilePdf(loanRequest: LoanRequest): ByteArray

}