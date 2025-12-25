package aston.lab.notificationsserver.controller

import aston.lab.notificationsserver.dto.response.CustomError
import aston.lab.notificationsserver.dto.request.NotificationFilterParams
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam

interface NotificationsController {

    @Operation(
        summary = "EP 7.2 Получение списка всех уведомлений Администратором",
        description = "Возвращает весь список отправленных системой уведомлений",
        security = [SecurityRequirement(name = "bearerAuth")],
        responses = [
            ApiResponse(responseCode = "200", description = "Успешный ответ со списком уведомлений"),
            ApiResponse(responseCode = "204", description = "Данные не найдены",
                content = [Content(mediaType = "application/json", schema = Schema(nullable = true))]),
            ApiResponse(
                responseCode = "400", description = "Некорректные параметры запроса",
                content = [Content(schema = Schema(implementation = CustomError::class))]),
            ApiResponse(responseCode = "401", description = "Ошибка авторизации",
                content = [Content(schema = Schema(implementation = CustomError::class))]),
            ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                content = [Content(schema = Schema(implementation = CustomError::class))]),
        ]
    )
    fun index(
        @Parameter(hidden = true)
        @RequestHeader("Authorization") authorization: String,
        @RequestParam(required = false) offset: Int = 1,
        @RequestParam(required = false) limit: Int = 20,
        @RequestParam(required = false) sort: List<String>? = null,
        @ModelAttribute filters: NotificationFilterParams,
    ): ResponseEntity<NotificationsPageResponseDto>
}
