package aston.lab.gatewayserver.controller.employee;

import aston.lab.gatewayserver.service.widget.NewsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import java.util.Map;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NewsGatewayController.class)
@DisplayName("Интеграционные тесты для NewsGatewayController")
class NewsGatewayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NewsService newsService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Nested
    @DisplayName("getNews")
    class GetNews {

        @Test
        @DisplayName("возвращает Ok, когда сервис отвечает корректно")
        void returnsOk_whenServiceRespondsSuccessfully() throws Exception {
            List<Map<String, Object>> mockResponse = List.of(
                    Map.of("id", 1, "title", "Новость 1")
            );
            Mockito.<ResponseEntity<?>>when(newsService.getNews(eq("ru"), eq(0)))
                    .thenReturn(ResponseEntity.ok(mockResponse));

            mockMvc.perform(get("/api/gateway/sitenews")
                            .param("lang", "ru")
                            .param("start", "0"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].title").value("Новость 1"));
        }

        @Test
        @DisplayName("возвращает 400, когда сервис кидает исключение")
        void returnsBadRequest_whenServiceReturns400() throws Exception {
            JsonNode error = mapper.createObjectNode()
                    .put("code", 400)
                    .put("error", "Error while acquiring data.")
                    .put("details", "Parameter 'start' must be >= 0");

            Mockito.<ResponseEntity<?>>when(newsService.getNews(eq("ru"), eq(-1)))
                    .thenReturn(ResponseEntity.badRequest().body(error));

            mockMvc.perform(get("/api/gateway/sitenews")
                            .param("lang", "ru")
                            .param("start", "-1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Error while acquiring data."));
        }

        @Test
        @DisplayName("возвращает 500, когда сервис кидает исключение")
        void returnsServerError_whenServiceThrowsException() throws Exception {
            JsonNode error = mapper.createObjectNode()
                    .put("code", 500)
                    .put("error", "Server error")
                    .put("details", "Please try again");

            Mockito.<ResponseEntity<?>>when(newsService.getNews(any(), any()))
                    .thenReturn(ResponseEntity.status(500).body(error));

            mockMvc.perform(get("/api/gateway/sitenews"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.error").value("Server error"));
        }

    }

}