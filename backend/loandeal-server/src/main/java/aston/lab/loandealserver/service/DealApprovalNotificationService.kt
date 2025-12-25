package aston.lab.loandealserver.service

import aston.lab.loandealserver.data.model.LoanDeal

interface DealApprovalNotificationService {

    fun sendNotification(loanDeal: LoanDeal)
}
