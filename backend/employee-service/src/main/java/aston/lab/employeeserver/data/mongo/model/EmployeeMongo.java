package aston.lab.employeeserver.data.mongo.model;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "employee")
public class EmployeeMongo {

    @Id
    private UUID employeeId;

    private List<EmployeeWidget> widgets;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeWidget {
        private UUID widgetId;
        private String nameMS;
        private Boolean visibilityWidget;
        private List<EmployeeStatus> statuses;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeStatus {
        private UUID statusId;
        private String name;
        private Boolean visibilityStatus;
        private String value;
    }

}
