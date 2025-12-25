package aston.lab.orchestratorserver.config.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ExceptionMessage {

    public static final String INVALID_REQUEST = "Некорректный запрос. Проверьте параметры.";

    public static final String VALIDATION_EXCEPTION = "Ошибка валидации";

    public static final String CANT_FOUND_DATA_BY_REQUEST =
            "Сервер не может найти данные согласно запросу.";

    public static final String SERVER_ERROR = "Ошибка сервера. Повторите попытку запроса позже.";

    public static final String HEADER_MISSING =
            "Некорректный запрос. Отсутствует один или несколько заголовков.";
}
