package aston.lab.discoveryserver

import lombok.extern.slf4j.Slf4j
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@Slf4j
class HelloController(
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @GetMapping("/hello")
    fun hello(): String {
        logger.info("Вызов метода /hello в java discovery server")
        return "Checking the service java discovery server"
    }

}
