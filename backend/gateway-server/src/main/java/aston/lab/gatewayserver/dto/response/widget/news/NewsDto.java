package aston.lab.gatewayserver.dto.response.widget.news;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class NewsDto {

    private Long id;

    private String tag;

    private String title;

    private String publishedAt;

    private String modifiedAt;

}
