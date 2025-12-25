package aston.lab.loandealserver.controller

import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

internal class HealthCheckControllerTest : AbstractMvcTest() {

    @Test
    @Throws(Exception::class)
    fun testHealthCheckWithoutParam() {
        mockMvc
            .perform(get("/api/v1.0/loan-deal/health-check"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.check").value(true))
    }

    @Test
    @Throws(Exception::class)
    fun testSuccessHealthCheck() {
        Mockito.`when`(loanRequestFeignClient.getHealthCheck(false)).thenReturn(true)
        mockMvc
            .perform(get("/api/v1.0/loan-deal/health-check").param("check", "true"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.check").value(true))
        Mockito.verify(loanRequestFeignClient).getHealthCheck(false)
    }

    @Test
    @Throws(Exception::class)
    fun testFailedHealthCheck() {
        Mockito.`when`(loanRequestFeignClient.getHealthCheck(false)).thenThrow(RuntimeException())
        mockMvc
            .perform(get("/api/v1.0/loan-deal/health-check").param("check", "true"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.check").value(false))
        Mockito.verify(loanRequestFeignClient).getHealthCheck(false)
    }
}
