package aston.lab.clientserver.data.model;

import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "client_representative")
public class ClientRepresentative {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    @Schema(description = "Идентификатор представителя клиента", example = "123e4567-e89b-12d3-a456-426614174000")
    @NotNull(message = "Идентификатор обязателен")
    private UUID id;

    @Column(name = "full_name", nullable = false)
    @Schema(description = "Полное имя представителя клиента", example = "Коломин Кирилл Вадимович")
    @NotNull(message = "Полное имя обязательно")
    private String fullName;

    @Column(name = "job_title", nullable = false)
    @Schema(description = "Должность представителя клиента", example = "Генеральный директор")
    @NotNull(message = "Должность обязательна")
    @Builder.Default
    private String jobTitle = "Генеральный директор"; // Задаем дефолтное значение

    @Column(name = "email", nullable = false)
    @Schema(description = "Email представителя клиента", example = "abc@gmail.com")
    @NotNull(message = "Email обязателен")
    private String email;

}