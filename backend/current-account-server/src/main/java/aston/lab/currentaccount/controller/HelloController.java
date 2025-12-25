package aston.lab.currentaccount.controller;

import aston.lab.currentaccount.dto.HelloDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class HelloController {

    @GetMapping("/hello")
    public HelloDto hello() {
        log.info("Вызов метода /hello в CurrentAccount server");
        return new HelloDto("Checking the CurrentAccount server");

    }

}
