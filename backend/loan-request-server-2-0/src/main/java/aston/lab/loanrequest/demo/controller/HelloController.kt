package aston.lab.loanrequest.demo.controller


import aston.lab.loanrequest.demo.dto.HelloControllerDto
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1.0/loanrequest-service")
class HelloController {

    private val log = LoggerFactory.getLogger(HelloController::class.java)

    @GetMapping("/hello")
    fun hello(): HelloControllerDto {
        log.info("Вызов метода hello() в loan request server")
        return HelloControllerDto("Checking the service loan request server")
    }

}