package aston.lab.currentaccount.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ConfigurationProperties(value = "kafka")
@Component
@Getter
@Setter
public class KafkaProperties {

    @NotNull
    @Valid
    private Headers headers = new Headers();

    @NotNull
    @Valid
    private Topics topics = new Topics();

    @NotNull
    @Valid
    private Producer producer = new Producer();

    @NotBlank(message = "Kafka bootstrap servers must be configured")
    private String bootstrapServers;

    @Getter
    @Setter
    public static class Headers {

        @NotBlank(message = "Kafka source service must be configured")
        private String serviceSource;

    }

    @Getter
    @Setter
    public static class Producer {

        @NotBlank(message = "Kafka Key Serializer must be configured")
        private String keySerializer;

        @NotBlank(message = "Kafka Value Serializer must be configured")
        private String valueSerializer;

        @NotBlank(message = "Kafka Acks must be configured")
        private String acks;

        @NotBlank(message = "Kafka retries must be configured")
        private String retries;

        @NotBlank(message = "Kafka enable or not idempotence must be configured")
        private String enableIdempotence;

        @NotBlank(message = "Kafka retry backoff must be configured")
        private String retryBackoffMs;

        @NotBlank(message = "Kafka backoff maximum must be configured")
        private String retryBackoffMaxMs;

        @NotBlank(message = "Kafka delivery timeout must be configured")
        private String deliveryTimeoutMs;

        @NotBlank(message = "Kafka request timeout must be configured")
        private String requestTimeoutMs;

    }

    @Getter
    @Setter
    public static class Topics {

        @NotBlank(message = "Topics autocreation must be configured")
        private String autoCreate;

        @NotNull
        @Valid
        CurrentAccountStatusWaiting currentAccountStatusWaiting = new CurrentAccountStatusWaiting();

        @NotNull
        @Valid
        CurrentAccountStatusUnderReview currentAccountStatusUnderReview = new CurrentAccountStatusUnderReview();

        @NotNull
        @Valid
        CurrentAccountStatusActive currentAccountStatusActive = new CurrentAccountStatusActive();
        @NotNull
        @Valid
        CurrentAccountStatusBlocked currentAccountStatusBlocked = new CurrentAccountStatusBlocked();
        @NotNull
        @Valid
        CurrentAccountStatusClosed currentAccountStatusClosed = new CurrentAccountStatusClosed();

        @NotNull
        @Valid
        PaymentTransferCompleted paymentTransferCompleted = new PaymentTransferCompleted();

        @NotNull
        @Valid
        CurrentAccountDeleteAccept currentAccountDeleteAccept = new CurrentAccountDeleteAccept();


        @Getter
        @Setter
        public static class CurrentAccountStatusWaiting {

            @NotBlank(message = "Name of Account Status Waiting topic must be configured.")
            private String name;

            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }

        @Getter
        @Setter
        public static class CurrentAccountStatusUnderReview {

            @NotBlank(message = "Name of Account Status Under Review topic must be configured.")
            private String name;

            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }

        @Getter
        @Setter
        public static class CurrentAccountStatusActive {

            @NotBlank(message = "Name of Account Status Active topic must be configured.")
            private String name;
            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }

        @Getter
        @Setter
        public static class CurrentAccountStatusBlocked {

            @NotBlank(message = "Name of Account Status Blocked topic must be configured.")
            private String name;

            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }

        @Getter
        @Setter
        public static class CurrentAccountStatusClosed {

            @NotBlank(message = "Name of Account Status Closed topic must be configured.")
            private String name;

            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }
        @Getter
        @Setter
        public static class PaymentTransferCompleted {

            @NotBlank(message = "Name of Payment Transfer Completed topic must be configured.")
            private String name;

            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }
        @Getter
        @Setter
        public static class CurrentAccountDeleteAccept {

            @NotBlank(message = "Name of Need To Accept Deleting topic must be configured.")
            private String name;

            @Min(value = 1, message = "Partitions must be at least 1")
            private int partitions;
        }

    }

}
