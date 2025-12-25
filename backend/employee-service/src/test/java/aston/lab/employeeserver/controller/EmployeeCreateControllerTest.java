package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeeCreateControllerImpl;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.employeeserver.dto.response.CreateEmployeeResponseDto;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.EmployeeCreateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeeCreateControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private static final String URL_CREATE_EMPLOYEE = "/api/v1.0/employees";

    private MockMvc mockMvc;

    @Mock
    private EmployeeCreateService employeeService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeCreateControllerImpl(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        EmployeeCreateControllerImpl controller = new EmployeeCreateControllerImpl(employeeService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private CreateEmployeeRequestDto getValidEmployee() {
        return CreateEmployeeRequestDto.builder().firstName("Иван").middleName("Иванов")
                .lastName("Иванович")
                .birthday("1990-01-01").startDate("2024-01-01")
                .positionId(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .managerId(UUID.fromString("e7c9de6e-472f-4ae4-8bb4-1fcb725d957b")).email("ivan@example.ru")
                .phoneNumber("+71234567890").series("1234").numberPass("567890")
                .issuedBy("ОВД Центральный").divisionCode("123-456").registrationAddress("г. Москва")
                .passIssuedOn(LocalDate.of(2010, 1, 1)).mainRole(1L)
                .additionalRoles(List.of(2L, 3L)).accountId(UUID.fromString("c9588a32-b331-401c-9385-9757b8041c93"))
                .build();
    }

    private MockMultipartFile createUserPart(String json) {
        return new MockMultipartFile(
                "user",
                "user.json",
                MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8)
        );
    }

    private MockMultipartFile createPhotoPart() {
        return new MockMultipartFile(
                "photo",
                "photo.jpg",
                "image/jpeg",
                "fake-image-content".getBytes(StandardCharsets.UTF_8)
        );
    }

    @Test
    @DisplayName("Успешное создание сотрудника с фото")
    void createEmployee_Returns201WithPhoto() throws Exception {
        CreateEmployeeResponseDto responseDto = new CreateEmployeeResponseDto(
                "201",
                "Сотрудник успешно создан",
                UUID.randomUUID()
        );

        when(employeeService.createEmployee(any(), any())).thenReturn(responseDto);

        mockMvc.perform(multipart(URL_CREATE_EMPLOYEE)
                        .file(createUserPart(objectMapper.writeValueAsString(getValidEmployee())))
                        .file(createPhotoPart())
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("201"))
                .andExpect(jsonPath("$.message").value("Сотрудник успешно создан"));

        verify(employeeService, times(1)).createEmployee(any(), any());
    }

    @Test
    @DisplayName("Создание сотрудника — ошибка при некорректном JSON")
    void createEmployee_Returns400WhenInvalidJson() throws Exception {
        MockMultipartFile userPart = createUserPart("INVALID JSON");

        mockMvc.perform(multipart(URL_CREATE_EMPLOYEE)
                        .file(userPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректный формат запроса. " +
                        "Проверьте отправленные данные"));

        verify(employeeService, never()).createEmployee(any(), any());
    }

    @Test
    @DisplayName("Создание сотрудника — ошибка при пустом JSON")
    void createEmployee_Returns400WhenEmptyJson() throws Exception {
        MockMultipartFile userPart = createUserPart("{}");

        mockMvc.perform(multipart(URL_CREATE_EMPLOYEE)
                        .file(userPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any(), any());
    }

    @Test
    @DisplayName("Успешное создание сотрудника без фото")
    void createEmployee_Returns201WithoutPhoto() throws Exception {
        CreateEmployeeResponseDto responseDto = new CreateEmployeeResponseDto(
                "201",
                "Сотрудник успешно создан",
                UUID.randomUUID()
        );

        when(employeeService.createEmployee(any(), isNull())).thenReturn(responseDto);

        mockMvc.perform(multipart(URL_CREATE_EMPLOYEE)
                        .file(createUserPart(objectMapper.writeValueAsString(getValidEmployee())))
                        // не передаем фото
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("201"))
                .andExpect(jsonPath("$.message").value("Сотрудник успешно создан"));

        verify(employeeService, times(1)).createEmployee(any(), isNull());
    }

}
