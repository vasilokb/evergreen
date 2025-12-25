package aston.lab.employeeserver.data.mongo.model;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "widgets")
public class WidgetMongo {

    @Id
    private UUID widgetId;

    private String nameMS;

    private List<WidgetStatus> statuses;

    @LastModifiedDate
    private LocalDateTime lastUpdated;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WidgetStatus {
        private UUID statusId;
        private String name;
    }

}
