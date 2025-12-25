package aston.lab.currentaccount.util;

import aston.lab.currentaccount.config.MessageConfig;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class MessageUtils {

    private final MessageSource messageSource;
    private final Locale locale = MessageConfig.DEFAULT_LOCALE;

    public MessageUtils(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String getMessage(String key) {
        return messageSource.getMessage(key, null, locale);
    }

    public String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, locale);
    }
}