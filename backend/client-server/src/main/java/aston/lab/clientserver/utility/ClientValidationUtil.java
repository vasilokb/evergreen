package aston.lab.clientserver.utility;

import aston.lab.clientserver.exception.CheckValidationException;
import lombok.extern.slf4j.Slf4j;
import java.util.regex.Pattern;

@Slf4j
public class ClientValidationUtil {

    private static final Pattern UUID_PATTERN = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-" +
            "[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    private static final Pattern INN_PATTERN = Pattern.compile("^\\d{10}$|^\\d{12}$");
    private static final Pattern OGRN_PATTERN = Pattern.compile("^\\d{13}$|^\\d{15}$");
    private static final int NAME_MIN_LENGTH = 2;

    public static boolean isValidId(String id) {
        return id != null && UUID_PATTERN.matcher(id).matches();
    }

    public static void checkNameInnOgrnValidation(String name, String inn, String ogrn) {
        if (name == null && inn == null && ogrn == null) {
            log.warn("Все параметры поиска (name, inn, ogrn) равны null");
            throw new CheckValidationException("Необходимо указать хотя бы один параметр поиска: название, " +
                    "ИНН или ОГРН.");
        }

        if (inn != null && !inn.trim().matches(INN_PATTERN.pattern())) {
            throw new CheckValidationException("ИНН должен содержать 10 или 12 цифр.");
        }
        if (ogrn != null && !ogrn.trim().matches(OGRN_PATTERN.pattern())) {
            throw new CheckValidationException("ОГРН должен содержать 13 или 15 цифр.");
        }
        if (name != null && name.trim().length() < NAME_MIN_LENGTH) {
            throw new CheckValidationException("Название компании должно содержать минимум 2 символа.");
        }
    }

}