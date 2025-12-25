package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.demo.integration.client.service.ClientService
import aston.lab.loanrequest.demo.integration.limit.service.LimitService
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/v1.0/loanrequest-service")
class HealthCheckController(
    private val clientService: ClientService,
    private val limitService: LimitService,
    private val orchestratorService: OrchestratorService,
) {

    private val log = LoggerFactory.getLogger(HealthCheckController::class.java)

    @GetMapping("/health-check")
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): Boolean {
        log.info("Получен запрос getHealthCheck с параметром check: {}", check)
        if (check) {
            return doFeignCheck()
        }
        return true
    }

    private fun doFeignCheck(): Boolean {

        var checkResult = true

        try {
            limitService.getHealthCheck(false)
            log.info("limit-server available")
        } catch (e: Exception) {
            checkResult = false
            log.info("limit-server not available")
        }

        try {
            clientService.getHealthCheck(false)
            log.info("client-server available")
        } catch (e: Exception) {
            checkResult = false
            log.info("client-server not available")
        }

        try {
            orchestratorService.getHealthCheck(false)
            log.info("orchestrator-server available")
        } catch (e: Exception) {
            checkResult = false
            log.info("orchestrator-server not available")
        }

        return checkResult

    }
}