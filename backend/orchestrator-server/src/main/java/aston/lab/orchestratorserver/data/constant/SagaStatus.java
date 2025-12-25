package aston.lab.orchestratorserver.data.constant;

public enum SagaStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    RETRYING,
    ROLLBACK
}
