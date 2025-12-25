package aston.lab.limitserver.controller;

import aston.lab.limitserver.integration.loandeal.feign.LoanDealFeignClient;
import aston.lab.limitserver.service.CalculateLimitService;
import aston.lab.limitserver.service.LimitCompensationService;
import aston.lab.limitserver.service.LimitServerAdminService;
import aston.lab.limitserver.service.LimitServerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Базовая конфигурация. Нужна для того, чтобы все тесты контроллеров использовали один контекст.
@WebMvcTest(
        controllers = {
            LimitServerController.class,
            LimitServerAdminController.class,
            HelloController.class,
            HeathCheckController.class,
            LimitCompensationController.class
        })
@ActiveProfiles("test")
public abstract class AbstractMvcTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @MockitoBean
    protected LoanDealFeignClient loanDealFeignClient;

    @MockitoBean
    protected LimitServerAdminService limitServerAdminService;

    @MockitoBean
    protected LimitServerService limitServerService;

    @MockitoBean
    protected CalculateLimitService calculateLimitService;

    @MockitoBean
    protected LimitCompensationService limitCompensationService;
}
