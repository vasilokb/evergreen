package aston.lab.gatewayserver.controller.employee;

import aston.lab.gatewayserver.service.widget.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway")
@RequiredArgsConstructor
public class NewsGatewayController {

    private final NewsService newsService;

    /**
     * Получение актуальных новостей с Московской Биржи (ISS API)
     *
     * @param lang  язык ("ru" по умолчанию)
     * @param start смещение (0 по умолчанию)
     * @return список новостей или ошибка
     */
    @GetMapping("/sitenews")
    public ResponseEntity<?> getNews(
            @RequestParam(defaultValue = "ru") String lang,
            @RequestParam(defaultValue = "0") Integer start
    ) {
        return newsService.getNews(lang, start);
    }

}
