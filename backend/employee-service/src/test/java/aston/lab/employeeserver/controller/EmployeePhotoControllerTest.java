package aston.lab.employeeserver.controller;

import aston.lab.employeeserver.controller.impl.EmployeePhotoControllerImpl;
import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import aston.lab.employeeserver.exception.handler.GlobalExceptionHandler;
import aston.lab.employeeserver.service.EmployeePhotoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class EmployeePhotoControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    {
        objectMapper.registerModule(new JavaTimeModule());
    }

    private final String EMPLOYEE_ID_STRING = "123e4567-e89b-12d3-a456-426614174000";
    private MockMvc mockMvc;

    @Mock
    private EmployeePhotoService employeePhotoService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeePhotoControllerImpl(employeePhotoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        EmployeePhotoControllerImpl controller = new EmployeePhotoControllerImpl(employeePhotoService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Успешное получение фото сотрудника - статус 200")
    void getEmployeePhoto_Success() throws Exception {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        byte[] photoData = "fake-image".getBytes();
        EmployeePhoto photo = new EmployeePhoto();
        photo.setContentType("image/jpeg");
        photo.setPhotoData(photoData);

        when(employeePhotoService.getPhotoByEmployeeId(employeeId)).thenReturn(photo);

        mockMvc.perform(get("/api/v1.0/employees/{id}/photo", employeeId))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/jpeg"))
                .andExpect(content().bytes(photoData));
    }

    @Test
    @DisplayName("Фото не найдено — 404 Not Found")
    void getEmployeePhoto_NotFound() throws Exception {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        when(employeePhotoService.getPhotoByEmployeeId(employeeId)).thenThrow(new EntityNotFoundException("Фото не найдено"));

        mockMvc.perform(get("/api/v1.0/employees/{id}/photo", employeeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Фото не найдено"));
    }

}
