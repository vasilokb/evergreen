package aston.lab.docstorage.controller;

import aston.lab.docstorage.data.dto.HelloDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/api/v1.0/docstorage-service/")
public class HelloController {

    @GetMapping("/hello")
    public HelloDto hello() {
        log.info("Вызов метода /hello в DocStorageService");
        return new HelloDto("Checking the DocStorageService");
    }

}
