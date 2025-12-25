package aston.lab.notificationsserver.controller.impl

import aston.lab.notificationsserver.controller.NotificationsController
import aston.lab.notificationsserver.dto.request.NotificationFilterParams
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import aston.lab.notificationsserver.exception.UnauthorizedException
import aston.lab.notificationsserver.exception.UserRoleException
import aston.lab.notificationsserver.service.NotificationsService
import aston.lab.notificationsserver.utils.NotificationSpecifications
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import io.swagger.v3.oas.annotations.Parameter
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.Base64

@RestController
@RequestMapping(value = ["/api/v1/notifications"], produces = ["application/json"])
class NotificationsControllerImpl(private val service: NotificationsService) : NotificationsController {

    @GetMapping("/index")
    override fun index(
        @Parameter(hidden = true)
        @RequestHeader("Authorization") authorization: String,
        @RequestParam(required = false) offset: Int,
        @RequestParam(required = false) limit: Int,
        @RequestParam(required = false) sort: List<String>?,
        @ModelAttribute filters: NotificationFilterParams,
    ): ResponseEntity<NotificationsPageResponseDto> {

        checkRoles(authorization)
        val pageable = getPaging(offset, limit, sort)
        val spec = NotificationSpecifications.Companion.getSpecifications(filters)
        val result = service.search(spec, pageable)

        return if (result.notifications.isEmpty()) ResponseEntity.noContent().build()
        else ResponseEntity.ok(result)
    }

    companion object {
        private fun checkRoles(authorization: String) {
            if (authorization.isBlank()) throw UnauthorizedException()
            val parseJwtToken = parseJwtToken(authorization)
            if (!parseJwtToken.containsKey("scope")) throw UnauthorizedException()
            val value = parseJwtToken.getValue("scope").split(',').toSet()
            if (!value.contains("admin")) throw UserRoleException()
        }

        private fun parseJwtToken(token: String): Map<String, String> {

            val split = token.removePrefix("Bearer").trim().split(".")
            if (split.size != 3) {
                throw UnauthorizedException()
            }
            val decode = Base64.getDecoder().decode(split[1])

            return ObjectMapper().registerKotlinModule()
                .readValue<Map<String, String>>(decode)
        }

        private fun getPaging(offset: Int, limit: Int, sort: List<String>?) =
            PageRequest.of(offset, limit, Sort.by(sort?.map { it.toOrder() } ?:
            listOf(Sort.Order.desc("sentTime"))))

        private fun String.toOrder(): Sort.Order =
            if (startsWith("-")) Sort.Order.desc(substring(1))
            else Sort.Order.asc(this)
    }
}
