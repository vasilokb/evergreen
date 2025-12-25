package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.ValidPhotoFile;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;

@Component
public class ValidPhotoFileValidator implements ConstraintValidator<ValidPhotoFile, MultipartFile> {

    private long maxSize;
    private String[] allowedTypes;

    @Override
    public void initialize(ValidPhotoFile constraintAnnotation) {
        maxSize = constraintAnnotation.maxSize();
        allowedTypes = constraintAnnotation.allowedTypes();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        // Проверка размера
        if (file.getSize() > maxSize) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("File size exceeds " + maxSize / 1024 / 1024 + " MB")
                    .addConstraintViolation();
            return false;
        }

        // Проверка типа файла
        String contentType = file.getContentType();
        if (contentType == null || !Arrays.asList(allowedTypes).contains(contentType)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Only " + Arrays.toString(allowedTypes) + " allowed")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}