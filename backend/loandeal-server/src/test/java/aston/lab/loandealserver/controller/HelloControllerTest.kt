package aston.lab.loandealserver.controller

import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class HelloControllerTest : AbstractMvcTest() {

    @Test
    @Throws(Exception::class)
    fun helloReturnStatusOk() {
        mockMvc
            .perform(get("/hello"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").isString())
            .andExpect(jsonPath("$.message").value("Checking the service loan deal server"))
    }
}
