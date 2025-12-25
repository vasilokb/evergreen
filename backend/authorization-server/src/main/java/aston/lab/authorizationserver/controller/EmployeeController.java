package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.ResponseCode;
import aston.lab.authorizationserver.dto.request.ChangeDefaultRoleRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeDeletionRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.dto.response.CreateEmployeeResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeDeletionResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeePhotoResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeResponseDto;
import aston.lab.authorizationserver.dto.response.PagedResponseDto;
import aston.lab.authorizationserver.dto.response.PhotoUpdateResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Tag(name = "EmployeeController")
public interface EmployeeController {

    @Operation(
            summary = "EP 2.2.1 Регистрация сотрудника администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью "Администратор" \
                    зарегистрировать нового пользователя (сотрудника или аудитора).
                    """
    )
    ResponseEntity<CreateEmployeeResponseDto> createEmployee(
            @RequestPart("user")
            CreateEmployeeRequestDto request,

            @RequestPart(value = "photo", required = false)
            MultipartFile photoFile,

            @Parameter(hidden = true)
            AuthenticationFacade auth
    );

    @Operation(
            summary = "EP 2.2.4 Удаление данных сотрудника",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью «Администратор» пометить на \
                    удаление сотрудника.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<EmployeeDeletionResponseDto> updateEmployeeDeletionStatus(
            @Parameter(description = "UUID сотрудника") UUID id,
            EmployeeDeletionRequestDto employeeDeletionRequestDto
    );

    @Operation(
            summary = "EP 2.2.13 Получение списка всех сотрудников банка",
            description = """
                    Данный метод позволяет авторизованному пользователю получить список всех сотрудников банка\
                    с возможностью фильтрации и пагинации.
                    """,
            parameters = {
                    @Parameter(name = "role", description = "Роль сотрудника (например, ADMIN)"),
                    @Parameter(name = "status", description = "Статус сотрудника (например, ACTIVE)"),
                    @Parameter(name = "page", description = "Номер страницы (начиная с 0)", example = "0"),
                    @Parameter(name = "size", description = "Размер страницы", example = "10"),
                    @Parameter(name = "sort", description = "Сортировка (например, 'fieldName' илл '-fieldName')")
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = ResponseCode.OK,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PagedResponseDto.class)
                    )
            )
    })
    ResponseEntity<PagedResponseDto<EmployeeResponseDto>> getFilteredEmployees(
            List<String> role,
            List<String> status,
            @Parameter(hidden = true) Pageable pageable
    );


    @Operation(
            summary = "EP 2.2.2 Редактикрование данных сотрудника",
            description = "Метод позволяет редактировать данные сотрудника"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<SuccessResponseDTO> updateEmployeeByAdmin(
            @Parameter(description = "UUID сотрудника") UUID id,
            EmployeeUpdateByAdminDto dto,
            @Parameter(description = "Фото сотрудника")
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @Parameter(hidden = true) AuthenticationFacade auth);

    @Operation(
            summary = "EP 2.2.11 Изменение статуса аккаунта",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью «Администратор» изменить \
                    статус аккаунта на активен, не активен или заблокирован.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<SuccessResponseDTO> changeAccountStatus(
            @Parameter(description = "UUID аккаунта") UUID id,
            ChangeEmployeeStatusRequestDto changeEmployeeStatusRequestDto
    );

    @Operation(
            summary = "EP 2.2.7 Изменение роли",
            description = "Данный метод позволяет изменить роль пользователя в системе"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "RoleNotFound",
                                    summary = "Роль не найдена",
                                    value = """
                                            {
                                                "status": 400,
                                                "message": "Роль SUPERUSER не найдена"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.FORBIDDEN,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotAvailableRole",
                                    summary = "У пользователя нет такой роли",
                                    value = """
                                            {
                                                "status": 403,
                                                "message": "Доступ запрещен"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<SuccessResponseDTO> changeDefaultRole(
            @Parameter(description = "UUID аккаунта") UUID id,
            ChangeDefaultRoleRequestDto changeDefaultRoleRequestDto,
            String refreshToken
    );

    @Operation(
            summary = "EP 2.2.3 Получение данных сотрудника US_2.2.3",
            description = """
                    Данный метод позволяет авторизованному пользователю (сотруднику) с ролью «Администратор», \
                    «Начальник отдела» или «Аудитор» просматривать данные сотрудников, чтобы использовать \
                    эту информацию для проверки соответствия, составления отчетов, управления доступом, \
                    в планировании и управлении сотрудниками.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = ResponseCode.OK,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmployeeByIdResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<EmployeeByIdResponseDto> getEmployeeById(
            @PathVariable("id") UUID id);

    @Operation(
            summary = "EP 2.2.14 Получение данных о фотографии сотрудника",
            description = "Данный метод позволяет авторизованному пользователю (сотруднику) получить данные о фото."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = ResponseCode.OK,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmployeePhotoResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<EmployeePhotoResponseDto> getEmployeePhoto(
            @PathVariable("id") UUID id);

    @Operation(
            summary = "EP 2.2.8 Смена пароля от аккаунта администратором",
            description = """
                    Данный метод позволяет авторизованному пользователю с ролью (Администратор) \
                    сменить пароль пользователя
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = ResponseCode.OK),
            @ApiResponse(
                    responseCode = ResponseCode.BAD_REQUEST,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "OldAndNewPasswordEq",
                                            summary = "Старый и новый пароли совпадают",
                                            value = """
                                                    {
                                                        "status": 400,
                                                        "message": "Новый пароль не соответствует требованиям, Старый и новый пароли совпадают"
                                                    }
                                                    """
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<ChangeEmployeePasswordByAdminResponseDto> changeEmployeePasswordByAdmin(
            @Parameter(description = "UUID пользователя") UUID id,
            ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto
    );

    @Operation(
            summary = "EP 2.2.15 Обновление фотографии сотрудника",
            description = "Данный метод позволяет авторизованному пользователю (сотруднику) обновить данные о фото."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"),
            @ApiResponse(responseCode = "400", description = "Unsupported Media Type",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "UnsupportedMediaType",
                                    summary = "Неверный формат фотографии",
                                    value = """
                                            {
                                                "status": 400,
                                                "message": "Unsupported Media Type"
                                            }
                                            """
                            )

                    )
            ),
            @ApiResponse(
                    responseCode = ResponseCode.NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "EmployeeNotFound",
                                    summary = "Сотрудник не найден",
                                    value = """
                                            {
                                                "status": 404,
                                                "message": "Сотрудник с таким ID не найден"
                                            }
                                            """
                            )

                    )
            )
    })
    ResponseEntity<PhotoUpdateResponseDto> updateEmployeePhoto(
            @PathVariable UUID id,
            @Valid @ModelAttribute EmployeePhotoRequestDto dto);

}
