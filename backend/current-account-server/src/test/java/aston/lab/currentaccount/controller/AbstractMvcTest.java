package aston.lab.currentaccount.controller;

import aston.lab.currentaccount.exception.handler.RestExceptionHandler;
import aston.lab.currentaccount.util.MessageUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        HelloController.class,
        RestExceptionHandler.class
})

@ActiveProfiles("test")
abstract class AbstractMvcTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @MockitoBean
    protected MessageUtils messageUtils;

}
