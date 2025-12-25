package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.api.DictionaryApi
import aston.lab.loanrequest.demo.service.LoanPledgeService
import aston.lab.loanrequest.demo.service.LoanPurposeService
import aston.lab.loanrequest.demo.service.LoanStatusService
import aston.lab.loanrequest.dto.LoanStatusDto
import aston.lab.loanrequest.dto.PledgeDto
import aston.lab.loanrequest.dto.PurposeDto
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1.0/loanrequest-service")
class DictionaryController(
    private val loanStatusService: LoanStatusService,
    private val loanPurposeService: LoanPurposeService,
    private val loanPledgeService: LoanPledgeService,
) : DictionaryApi {

    override fun getPledge(): ResponseEntity<List<PledgeDto>> {
        return ResponseEntity.ok(loanPledgeService.getAllPledges())
    }

    override fun getPurposes(): ResponseEntity<List<PurposeDto>> {
        return ResponseEntity.ok(loanPurposeService.getAllPurposes())
    }

    override fun getStatuses(@RequestParam(required = false) statusId: Int?): ResponseEntity<List<LoanStatusDto>> {
        val statusList: List<LoanStatusDto> = statusId?.let {
            listOf(loanStatusService.getStatusDtoById(statusId))
        } ?: loanStatusService.getAllStatusDtos()
        return ResponseEntity.ok(statusList)
    }

}