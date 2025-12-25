package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.ProfileControllerImpl;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.ProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    private static final String URL_GET_EMPLOYEE_PROFILE = "/api/v1.0/profile/%s";

    private MockMvc mockMvc;

    @Mock
    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProfileControllerImpl(profileService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getEmployeeProfileReturnOkWhenValidEmployeeId() throws Exception {

        UUID validEmployeeId = UUID.randomUUID();

        ResultActions resultActions = mockMvc
                .perform(
                        get(String.format(URL_GET_EMPLOYEE_PROFILE, validEmployeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk());

        verify(profileService, times(1)).getEmployeeProfile(any());
    }

    @Test
    void getEmployeeProfileReturnBadRequestWhenInvalidEmployeeId() throws Exception {

        String invalidEmployeeId = "invalid-uuid";

        ResultActions resultActions = mockMvc
                .perform(
                        get(String.format(URL_GET_EMPLOYEE_PROFILE, invalidEmployeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Неверный формат параметра 'id': invalid-uuid"));

        verify(profileService, times(0)).getEmployeeProfile(any());
    }

}