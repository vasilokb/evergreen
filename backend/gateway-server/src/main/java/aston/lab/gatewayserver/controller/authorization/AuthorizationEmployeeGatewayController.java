package aston.lab.gatewayserver.controller.authorization;

import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Tag(name = "AuthorizationController")
public interface AuthorizationEmployeeGatewayController {

    @Operation(
            summary = "EP 2.2.1 Регистрация сотрудника администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью "Администратор" \
                    зарегистрировать нового пользователя (сотрудника или аудитора).
                    """
    )
    ResponseEntity<GatewayResponseDTO> createEmployee(JsonNode request, MultipartFile photoFile);

    @Operation(
            summary = "EP 2.2.4 Удаление данных сотрудника",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью «Администратор» пометить на \
                    удаление сотрудника.
                    """
    )
    ResponseEntity<Void> updateEmployeeDeletionStatus(UUID id, JsonNode employeeDeletionRequestJson);

    @Operation(
            summary = "EP 2.2.13 Получение списка всех сотрудников банка",
            description = """
                    Данный метод позволяет авторизованному пользователю получить список всех сотрудников банка\
                    с возможностью фильтрации и пагинации.
                    """
    )
    ResponseEntity<GatewayResponseDTO> getFilteredEmployees(List<String> role, List<String> status,
                                                            int page, int size, String sort);

    @Operation(
            summary = "EP 2.2.2 Редактикрование данных сотрудника",
            description = "Метод позволяет редактировать данные сотрудника"
    )
    ResponseEntity<Void> updateEmployeeByAdmin(UUID id, JsonNode employeeByAdminJson);

    @Operation(
            summary = "EP 2.2.11 Изменение статуса аккаунта",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью «Администратор» изменить \
                    статус аккаунта на активен, не активен или заблокирован.
                    """
    )
    ResponseEntity<Void> changeAccountStatus(UUID id, JsonNode changeEmployeeStatusRequestJson);

    @Operation(
            summary = "EP 2.2.7 Изменение роли",
            description = "Данный метод позволяет изменить роль пользователя в системе"
    )
    ResponseEntity<Void> changeDefaultRole(UUID id, JsonNode changeDefaultRoleRequestJson);

    @Operation(
            summary = "EP 2.2.3 Получение данных сотрудника US_2.2.3",
            description = """
                    Данный метод позволяет авторизованному пользователю (сотруднику) с ролью «Администратор», \
                    «Начальник отдела» или «Аудитор» просматривать данные сотрудников, чтобы использовать \
                    эту информацию для проверки соответствия, составления отчетов, управления доступом, \
                    в планировании и управлении сотрудниками.
                    """
    )
    ResponseEntity<GatewayResponseDTO> getEmployeeById(UUID id);

    @Operation(
            summary = "EP 2.2.14 Получение данных о фотографии сотрудника",
            description = "Данный метод позволяет авторизованному пользователю (сотруднику) получить данные о фото."
    )
    ResponseEntity<GatewayResponseDTO> getEmployeePhoto(UUID id);

    @Operation(
            summary = "EP 2.2.8 Смена пароля от аккаунта администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью (Администратор) \
                    сменить пароль пользователя
                    """
    )
    ResponseEntity<Void> changeEmployeePasswordByAdmin(UUID id, JsonNode changeEmployeePasswordByAdminRequestJson);

    @Operation(
            summary = "EP 2.2.15 Обновление фотографии сотрудника",
            description = "Данный метод позволяет авторизованному пользователю (сотруднику) обновить данные о фото."
    )
    ResponseEntity<GatewayResponseDTO> updateEmployeePhoto(UUID id, JsonNode photoEmployeeJson);

}
