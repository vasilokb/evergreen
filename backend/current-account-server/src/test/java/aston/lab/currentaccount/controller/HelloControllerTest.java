package aston.lab.currentaccount.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HelloControllerTest  extends AbstractMvcTest {

    @Nested
    @DisplayName("Вызов метода hello")
    class Hello {

        @Test
        @DisplayName("Возвращает строку Checking the CurrentAccount server")
        void returnsOk() throws Exception {
            mockMvc.perform(get("/hello")).
                    andExpect(status().isOk()).
                    andExpect(jsonPath("$.message").isString()).
                    andExpect(jsonPath("$.message").value("Checking the CurrentAccount server"));

        }

    }

}
