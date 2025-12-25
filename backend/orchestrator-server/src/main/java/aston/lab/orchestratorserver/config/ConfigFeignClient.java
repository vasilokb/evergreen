package aston.lab.orchestratorserver.config;

import aston.lab.orchestratorserver.integration.client.feign.ClientFeignClient;
import aston.lab.orchestratorserver.integration.currentaccount.feign.CurrentAccountFeignClient;
import aston.lab.orchestratorserver.integration.limit.feign.LimitFeignClient;
import aston.lab.orchestratorserver.integration.loanrequest.feign.LoanRequestFeignClient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
@AllArgsConstructor
public class ConfigFeignClient {

    private final LimitFeignClient limitFeignClient;
    private final LoanRequestFeignClient loanRequestFeignClient;
    private final ClientFeignClient clientFeignClient;
    private final CurrentAccountFeignClient currentAccountFeignClient;
}
