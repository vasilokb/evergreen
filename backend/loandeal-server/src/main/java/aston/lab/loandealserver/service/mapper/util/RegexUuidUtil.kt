package aston.lab.loandealserver.service.mapper.util

object RegexUuidUtil {
    @JvmStatic
    val UUID_PATTERN = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")
}
