package aston.lab.gatewayserver.service.widget;

import aston.lab.gatewayserver.config.feign.news.NewsClient;
import aston.lab.gatewayserver.dto.response.widget.news.NewsDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты для NewsService")
public class NewsServiceTest {

    @Mock
    private NewsClient newsClient;
    @InjectMocks
    private NewsService newsService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Nested
    @DisplayName("Метод getNews")
    class GetNews {

        @Test
        @DisplayName("возвращает список когда получает верный ответ")
        void returnsList_whenResponseIsValid() throws Exception {
            String json = """
                    {
                      "sitenews": {
                        "columns": ["id", "tag", "title", "published_at", "modified_at"],
                        "data": [
                          [1, "site", "Заголовок", "2025-01-01 10:00:00", "2025-01-01 11:00:00"]
                        ]
                      }
                    }
                    """;
            JsonNode node = mapper.readTree(json);

            when(newsClient.getNews("ru", 0)).thenReturn(ResponseEntity.ok(node));

            ResponseEntity<?> response = newsService.getNews("ru", 0);

            assertThat(response.getStatusCode().value()).isEqualTo(200);
            List<?> body = (List<?>) response.getBody();
            assertThat(body).isNotEmpty();
            assertThat(((NewsDto) body.get(0)).getTitle()).isEqualTo("Заголовок");
        }

        @Test
        @DisplayName("возвращает 500 когда тело ответа пустое")
        void returnsServerError_whenResponseBodyIsNull() {
            when(newsClient.getNews("ru", 0)).thenReturn(ResponseEntity.ok(null));

            ResponseEntity<?> response = newsService.getNews("ru", 0);

            assertThat(response.getStatusCode().value()).isEqualTo(500);
            assertThat(((JsonNode) response.getBody()).get("error").asText()).isEqualTo("Server error");
        }

        @Test
        @DisplayName("возвращает 500 при ошибке сервера")
        void returnsServerError_whenClientThrowsException() {
            when(newsClient.getNews("ru", 0)).thenThrow(new RuntimeException("500 Server error"));

            ResponseEntity<?> response = newsService.getNews("ru", 0);

            assertThat(response.getStatusCode().value()).isEqualTo(500);
            assertThat(((JsonNode) response.getBody()).get("error").asText()).isEqualTo("Server error");
        }

        @Test
        @DisplayName("возвращает 400 при ошибке на стороне клиента")
        void returnsBadRequest_whenClientThrows400Error() {
            when(newsClient.getNews("ru", -1)).thenThrow(new RuntimeException("400 Bad Request"));

            ResponseEntity<?> response = newsService.getNews("ru", -1);

            assertThat(response.getStatusCode().value()).isEqualTo(400);
            assertThat(((JsonNode) response.getBody()).get("error").asText())
                    .isEqualTo("Error while acquiring data.");
        }

    }

}
