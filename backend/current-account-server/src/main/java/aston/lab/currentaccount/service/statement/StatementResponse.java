package aston.lab.currentaccount.service.statement;

import lombok.Builder;
import lombok.Data;
import org.springframework.http.MediaType;
import org.springframework.core.io.Resource;

@Data
@Builder
public class StatementResponse {
    private Resource resource;
    private MediaType contentType;
    private String contentDisposition;
}
