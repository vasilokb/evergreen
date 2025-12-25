package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.service.RoleService;
import aston.lab.authorizationserver.validator.RequestHeadersArgumentResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class RoleControllerImplTest {

    private final static String BASE_URL = "/v1.0/role";

    private MockMvc mockMvc;

    @Mock
    private RoleService roleService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new RoleControllerImpl(roleService))
                .setCustomArgumentResolvers(new RequestHeadersArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Получение списка ролей с ответом 200")
    void getAllRoles_Response_200() throws Exception {
        mockMvc.perform(get(BASE_URL)).andDo(print()).andExpect(status().isOk());
    }

}
