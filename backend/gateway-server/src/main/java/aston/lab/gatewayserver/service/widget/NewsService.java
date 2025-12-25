package aston.lab.gatewayserver.service.widget;

import aston.lab.gatewayserver.config.feign.news.NewsClient;
import aston.lab.gatewayserver.dto.response.widget.news.NewsDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsClient newsClient;

    public ResponseEntity<?> getNews(String lang, Integer start) {
        try {
            ResponseEntity<JsonNode> response = newsClient.getNews(lang, start);
            JsonNode body = response.getBody();

            if (body == null || !body.has("sitenews")) {
                return ResponseEntity.status(500)
                        .body(buildError(500, "Server error", "Empty response from MOEX"));
            }

            JsonNode dataArray = body.path("sitenews").path("data");
            List<NewsDto> newsList = new ArrayList<>();

            for (JsonNode arr : dataArray) {
                if (arr.isArray() && arr.size() >= 5) {
                    newsList.add(NewsDto.builder()
                            .id(arr.get(0).asLong())
                            .tag(arr.get(1).asText())
                            .title(arr.get(2).asText())
                            .publishedAt(arr.get(3).asText())
                            .modifiedAt(arr.get(4).asText())
                            .build());
                }
            }

            return ResponseEntity.ok(newsList);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("400")) {
                return ResponseEntity.badRequest()
                        .body(buildError(400, "Error while acquiring data.",
                                "Parameter 'start' must be >= 0"));
            }
            return ResponseEntity.status(500)
                    .body(buildError(500, "Server error", "Please try again"));
        }
    }

    private ObjectNode buildError(int code, String error, String details) {
        ObjectNode node = new ObjectNode(JsonNodeFactory.instance);
        node.put("code", code);
        node.put("error", error);
        node.put("details", details);
        return node;
    }

}
