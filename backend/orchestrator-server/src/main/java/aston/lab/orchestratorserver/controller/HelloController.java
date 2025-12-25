package aston.lab.orchestratorserver.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
class HelloController {

    @GetMapping("/hello")
    public String hello() {
        log.info("Вызов метода /hello в java gateway server");
        return "Checking the service java discovery server";
    }
}
