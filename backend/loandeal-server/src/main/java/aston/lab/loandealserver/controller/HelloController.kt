package aston.lab.loandealserver.controller

import aston.lab.loandealserver.dto.HelloControllerDto
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController {

    private val log = LoggerFactory.getLogger(HelloController::class.java)

    @GetMapping("/hello")
    fun hello(): HelloControllerDto {
        log.info("Вызов метода hello() в loan deal server")
        return HelloControllerDto("Checking the service loan deal server")
    }
}
