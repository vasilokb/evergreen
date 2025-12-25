package aston.lab.gatewayserver.config.feign.news;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "news-service",
        url = "${gateway.services.news-service.base-url}"
)
public interface NewsClient {

    @GetMapping("/sitenews.json")
    ResponseEntity<JsonNode> getNews(
            @RequestParam(defaultValue = "ru") String lang,
            @RequestParam(defaultValue = "0") Integer start
    );

}
