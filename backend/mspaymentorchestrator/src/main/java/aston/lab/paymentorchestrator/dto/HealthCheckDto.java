package aston.lab.paymentorchestrator.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HealthCheckDto {
    
    private boolean status;
    private String message;
    private LocalDateTime timestamp;
    private String serviceName;

    public HealthCheckDto(boolean status) {
        this.status = status;
        this.message = status ? "Service is healthy" : "Service is unavailable";
        this.timestamp = LocalDateTime.now();
        this.serviceName = "paymentorchestrator-server";
    }

    public HealthCheckDto(boolean status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.serviceName = "paymentorchestrator-server";
    }

}
