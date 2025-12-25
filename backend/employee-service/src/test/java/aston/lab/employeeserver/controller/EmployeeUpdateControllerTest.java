package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeeUpdateControllerImpl;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.EmployeeUpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeeUpdateControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private static final String URL_UPDATE_EMPLOYEE = "/api/v1.0/employees/%s";
    private static final UUID employeeId = UUID.randomUUID();

    private MockMvc mockMvc;

    @Mock
    private EmployeeUpdateService employeeService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeUpdateControllerImpl(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        EmployeeUpdateControllerImpl controller = new EmployeeUpdateControllerImpl(employeeService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // Метод для создания MockMultipartFile с JSON пользователя
    private MockMultipartFile createUserPart(String json) {
        return new MockMultipartFile(
                "user",
                "user.json",
                MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8)
        );
    }

    //Объект для обновления сотрудника
    private EmployeeUpdateRequestDto getValidEmployeeUpdateRequestDto() {
        EmployeeUpdateRequestDto.PersonalData personalData = EmployeeUpdateRequestDto.PersonalData.builder()
                .firstName("Иван").middleName("Иванов")
                .lastName("Иванович")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2025, 1, 1))
                .positionId(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .phoneNumber("71234567890").deleted(false).build();
        EmployeeUpdateRequestDto.RoleData roleData = EmployeeUpdateRequestDto.RoleData.builder()
                .additionalRoles(List.of(2L, 3L)).mainRole(1L).email("ivam@example.ru").build();
        return EmployeeUpdateRequestDto.builder().personalData(personalData)
                .roleData(roleData).build();
    }

    @Test
    @DisplayName("Успешное редактирование данных сотрудника")
    void updateEmployeeReturn200() throws Exception {
        MockMultipartFile file = createUserPart(objectMapper.writeValueAsString(getValidEmployeeUpdateRequestDto()));

        mockMvc.perform(multipart(URL_UPDATE_EMPLOYEE.formatted(employeeId))
                .file(file)
                .with(request -> {
                    request.setMethod(HttpMethod.PATCH.name());
                    return request;
                })).andDo(print()).andExpect(status().isOk());

        verify(employeeService, times(1)).updateEmployee(employeeId,
                getValidEmployeeUpdateRequestDto(), null);
    }

    @Test
    @DisplayName("Ошибка при обновлении, невалидные данные")
    void updateEmployeeWithInvalidIdTest() throws Exception {
        EmployeeUpdateRequestDto employeeUpdateRequestDto = getValidEmployeeUpdateRequestDto();
        employeeUpdateRequestDto.getPersonalData().setPhoneNumber("+gftehd");

        mockMvc.perform(multipart(URL_UPDATE_EMPLOYEE.formatted(employeeId))
                .file(createUserPart(objectMapper.writeValueAsString(employeeUpdateRequestDto)))
                .with(request -> {
                    request.setMethod(HttpMethod.PATCH.name());
                    return request;
                })).andDo(print()).andExpect(status().isBadRequest());

        verify(employeeService, never()).updateEmployee(any(), any(), any());
    }

    @Test
    @DisplayName("Возвращает 200 с сообщение 'Отсутствуют данные для обновления'")
    void updateEmployeeEmptyRequestReturn200() throws Exception {
        mockMvc.perform(multipart(URL_UPDATE_EMPLOYEE.formatted(employeeId))
                .with(request -> {
                    request.setMethod(HttpMethod.PATCH.name());
                    return request;
                })).andDo(print()).andExpect(status().isOk()).andExpect(jsonPath("$.message")
                .value("Отсутствуют данные для обновления"));

        verify(employeeService, never()).updateEmployee(any(), any(), any());
    }

}
