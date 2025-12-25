package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.impl.EmployeeControllerImpl;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.response.EmployeeDeletionResponseDto;
import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.filter.JwtAuthentication;
import aston.lab.authorizationserver.mapper.PaginationMapper;
import aston.lab.authorizationserver.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeeControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private static final String URL_GET_EMPLOYEE = "/v1.0/employees/%s";
    private static final String URL_GET_EMPLOYEES = "/v1.0/employees";
    private static final String URL_CREATE_EMPLOYEE = "/v1.0/employees";
    private static final String URL_UPDATE_EMPLOYEE = "/v1.0/employees/edit/%s";
    private static final String URL_PATCH_PASSWORD_BY_ADMIN = "/v1.0/employees/%s";
    private static final String URL_PATCH_EMPLOYEE_DELETE = "/v1.0/employees/%s/delete";
    private static final String URL_PATCH_EMPLOYEE_STATUS = "/v1.0/employees/%s/status";
    private static final SecurityContext SECURITY_CONTEXT;

    static {
        SECURITY_CONTEXT = SecurityContextHolder.getContext();
        var auth = new JwtAuthentication(null, "987e6543-e21b-45c9-b678-123456789abc", null);
        SECURITY_CONTEXT.setAuthentication(auth);
        SecurityContextHolder.setContext(SECURITY_CONTEXT);
    }

    private MockMvc mockMvc;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private PaginationMapper paginationMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeControllerImpl(employeeService, paginationMapper))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    //Объект для обновления сотрудника
    private EmployeeUpdateByAdminDto getValidEmployeeUpdateByAdminDto() {
        EmployeeUpdateByAdminDto.PersonalData personalData = EmployeeUpdateByAdminDto.PersonalData.builder()
                .firstName("123141").middleName("Иванов")
                .lastName("Иванович")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2025, 1, 1))
                .positionId(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .number("71234567890").isDeleted(false).build();
        EmployeeUpdateByAdminDto.RoleData roleData = EmployeeUpdateByAdminDto.RoleData.builder()
                .mainRole("ROLE_ADMIN").email("ivam@example.ru").build();
        return EmployeeUpdateByAdminDto.builder().personalData(personalData)
                .roleData(roleData).build();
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

    @Test
    void getEmployeeByIdReturnOkWhenValidEmployeeId() throws Exception {
        // Arrange
        UUID validEmployeeId = UUID.randomUUID();

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        get(String.format(URL_GET_EMPLOYEE, validEmployeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).getEmployeeById(validEmployeeId);
    }

    @Test
    void getEmployeeByIdReturnBadRequestWhenInvalidEmployeeId() throws Exception {
        // Arrange
        String invalidEmployeeId = "invalid-uuid";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        get(String.format(URL_GET_EMPLOYEE, invalidEmployeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Неверный формат параметра 'id': invalid-uuid"));

        verify(employeeService, times(0)).getEmployeeById(any());
    }

    @Test
    void getEmployeeReturnOkWhenValidEmployeeId() throws Exception {
        // Arrange

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        get(URL_GET_EMPLOYEES)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).getFilteredEmployees(any(), any(), any());
    }

    @Test
    void createEmployeeReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "firstName": "Иван",
                    "middleName": "Петрович",
                    "lastName": "Сидоров",
                    "birthday": "1990-05-20",
                    "startDate": "2022-01-10",
                    "positionId": "123e4567-e89b-12d3-a456-426614174000",
                    "managerId": "987e6543-e21b-45c9-b678-123456789abc",
                    "email": "ivan.sidorov@example.com",
                    "phoneNumber": "+79211234567",
                    "series": "4509",
                    "numberPass": "123456",
                    "issuedBy": "Отдел УФМС России",
                    "divisionCode": "770-001",
                    "registrationAddress": "Москва, ул. Ленина, 10",
                    "createPass": "2015-06-25",
                    "mainRole": 1,
                    "additionalRoles": [2, 3, 4]
                }
                """;

        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                MediaType.APPLICATION_JSON_VALUE,
                validBody.getBytes(StandardCharsets.UTF_8)
        );

        // Act
        ResultActions resultActions = mockMvc.perform(
                multipart(URL_CREATE_EMPLOYEE)
                        .file(userPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
        ).andDo(print());

        // Assert
        resultActions
                .andExpect(status().isCreated());

        verify(employeeService, times(1)).createEmployee(any(), any(), any());
    }

    @Test
    void createEmployeeReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange
        String invalidBody = "INVALID BODY";

        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                MediaType.APPLICATION_JSON_VALUE,
                invalidBody.getBytes(StandardCharsets.UTF_8)
        );

        // Act
        ResultActions resultActions = mockMvc.perform(
                multipart(URL_CREATE_EMPLOYEE)
                        .file(userPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
        ).andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Предоставлен неверный тип данных"));

        verify(employeeService, times(0)).createEmployee(any(), any(), any());
    }

    @Test
    void createEmployeeReturnBadRequestWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";

        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                MediaType.APPLICATION_JSON_VALUE,
                invalidBody.getBytes(StandardCharsets.UTF_8)
        );

        // Act
        ResultActions resultActions = mockMvc.perform(
                multipart(URL_CREATE_EMPLOYEE)
                        .file(userPart)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
        ).andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest());

        verify(employeeService, times(0)).createEmployee(any(), any(), any());
    }


    @Test
    void updateEmployeeByAdminReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange

        EmployeeUpdateByAdminDto employeeUpdateRequestDto = getValidEmployeeUpdateByAdminDto();
        employeeUpdateRequestDto.getPersonalData().setFirstName("+gftehd");

        MockMultipartFile invalidBody = createUserPart(objectMapper.writeValueAsString(employeeUpdateRequestDto));

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        multipart(String.format(URL_UPDATE_EMPLOYEE, UUID.randomUUID()))
                                .file(invalidBody).with(request -> {
                                    request.setMethod(HttpMethod.PATCH.name());
                                    return request;
                                })
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest());

        verify(employeeService, times(0)).updateEmployee(any(), any(), any(), any());
    }

    @Test
    @Disabled
    void updateEmployeeByAdminReturnOkWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";
        UUID employeeId = UUID.randomUUID();

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(String.format(URL_UPDATE_EMPLOYEE, employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).updateEmployee(eq(employeeId), any(), any(), any());
    }

    @Test
    @Disabled
    void updateEmployeeByAdminReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "firstName": "Иван",
                    "middleName": "Петрович",
                    "lastName": "Сидоров",
                    "birthday": "1990-05-20",
                    "startDate": "2022-01-10",
                    "positionId": "123e4567-e89b-12d3-a456-426614174000",
                    "managerId": "987e6543-e21b-45c9-b678-123456789abc",
                    "email": "ivan.sidorov@example.com",
                    "phoneNumber": "+79211234567",
                    "series": "4509",
                    "numberPass": "123456",
                    "issuedBy": "Отдел УФМС России",
                    "divisionCode": "770-001",
                    "registrationAddress": "Москва, ул. Ленина, 10",
                    "createPass": "2015-06-25",
                    "mainRole": 1,
                    "additionalRoles": [2, 3, 4]
                }
                """;
        UUID employeeId = UUID.randomUUID();

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(String.format(URL_UPDATE_EMPLOYEE, employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).updateEmployee(eq(employeeId), any(), any(), any());
    }

    @Test
    void updateEmployeeDeletionStatusReturnOkWhenValidRequest() throws Exception {
        // Arrange
        UUID employeeId = UUID.randomUUID();
        String validBody = """
                {
                    "isDeleted": true,
                    "endDate": "2025-08-10"
                }
                """;
        EmployeeDeletionResponseDto mockResponse = new EmployeeDeletionResponseDto(true, "BLOCKED");
        when(employeeService.updateEmployeeDeletionStatus(eq(employeeId), any()))
                .thenReturn(mockResponse);


        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(String.format(URL_PATCH_EMPLOYEE_DELETE, employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isDeleted").value(true))
                .andExpect(jsonPath("$.status").value("BLOCKED"));

        verify(employeeService, times(1))
                .updateEmployeeDeletionStatus(eq(employeeId), any());
    }

    @Test
    void updateEmployeeDeletionStatusReturnBadRequestWhenInvalidBody() throws Exception {

        UUID employeeId = UUID.randomUUID();
        String invalidBody = "INVALID BODY";

        ResultActions resultActions = mockMvc
                .perform(
                        patch(String.format(URL_PATCH_EMPLOYEE_DELETE, employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Предоставлен неверный тип данных"));

        verify(employeeService, times(0))
                .updateEmployeeDeletionStatus(any(), any());
    }

    @Test
    void updateEmployeeDeletionStatusReturnConflictWhenEndDateBeforeStartDate() throws Exception {
        // Arrange
        UUID employeeId = UUID.randomUUID();
        String invalidBody = """
                {
                    "isDeleted": true,
                    "endDate": "2000-01-01"
                }
                """;

        when(employeeService.updateEmployeeDeletionStatus(eq(employeeId), any()))
                .thenThrow(new IllegalArgumentException("Дата увольнения идёт после даты найма"));

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(String.format(URL_PATCH_EMPLOYEE_DELETE, employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Дата увольнения идёт после даты найма"));

        verify(employeeService, times(1))
                .updateEmployeeDeletionStatus(eq(employeeId), any());
    }

    @Test
    @DisplayName("Успешное изменение статуса")
    void changeAccountStatus_Return_200() throws Exception {
        UUID employeeId = UUID.randomUUID();
        String json = """
                {
                  "status": "ACTIVE"
                }""";

        mockMvc.perform(patch(URL_PATCH_EMPLOYEE_STATUS.formatted(employeeId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("message").value("Статус обновлен"));
    }

    @Test
    @DisplayName("Успешное изменение статуса")
    void changeAccountStatus_Return_400() throws Exception {
        UUID employeeId = UUID.randomUUID();
        String json = "invalid json";

        mockMvc.perform(patch(URL_PATCH_EMPLOYEE_STATUS.formatted(employeeId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

}
