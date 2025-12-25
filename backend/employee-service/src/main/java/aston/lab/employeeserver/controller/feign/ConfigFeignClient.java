package aston.lab.employeeserver.controller.feign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ConfigFeignClient {

    @Autowired
    public AuthorizationClient authClient;

}

