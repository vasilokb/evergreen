package aston.lab.docstorage.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class HelloControllerTest extends AbstractMvcTest {

    @Nested
    @DisplayName("Тест для метода hello")
    class Hello {

        @Test
        @DisplayName("Проверка успешного вызова метода hello")
        void hello_shouldReturnsOk() throws Exception {
            mockMvc.perform(get("/api/v1.0/docstorage-service/hello"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").isString());
        }

    }

}
