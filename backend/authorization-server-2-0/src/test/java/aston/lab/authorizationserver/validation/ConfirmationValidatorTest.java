package aston.lab.authorizationserver.validation;

import aston.lab.authorizationserver.annotation.ConfirmField;
import aston.lab.authorizationserver.validator.ConfirmationValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConfirmationValidatorTest {

    private ConfirmationValidator validator = new ConfirmationValidator();

    @Mock
    private ConfirmField constraintAnnotation;

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("initialize должен устанавливать поля из аннотации")
    void initialize_ShouldSetFieldsFromAnnotation() {

        when(constraintAnnotation.field()).thenReturn("password");
        when(constraintAnnotation.fieldToCompare()).thenReturn("confirmPassword");
        when(constraintAnnotation.message()).thenReturn("Поля должны совпадать");

        validator.initialize(constraintAnnotation);

        verify(constraintAnnotation).field();
        verify(constraintAnnotation).fieldToCompare();
        verify(constraintAnnotation).message();
    }

    @Test
    @DisplayName("isValid должен возвращать false для null объекта")
    void isValid_ShouldReturnFalseForNullObject() {

        boolean result = validator.isValid(null, context);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("isValid должен возвращать true для совпадающих полей")
    void isValid_ShouldReturnTrueForMatchingFields() {

        setupValidator("password", "confirmPassword", "Поля должны совпадать");
        TestClass testObject = new TestClass("123", "123");
        setupContextMocks();

        boolean result = validator.isValid(testObject, context);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("isValid должен возвращать false для несовпадающих полей")
    void isValid_ShouldReturnFalseForNonMatchingFields() {

        setupValidator("password", "confirmPassword", "Поля должны совпадать");
        TestClass testObject = new TestClass("123", "456");
        setupContextMocks();

        boolean result = validator.isValid(testObject, context);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("isValid должен возвращать false если одно из полей null")
    void isValid_ShouldReturnFalseWhenOneFieldIsNull() {

        setupValidator("password", "confirmPassword", "Поля должны совпадать");
        TestClass testObject = new TestClass(null, "123");
        setupContextMocks();

        boolean result = validator.isValid(testObject, context);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("isValid должен настраивать контекст валидации")
    void isValid_ShouldConfigureValidationContext() {

        setupValidator("password", "confirmPassword", "Custom message");
        TestClass testObject = new TestClass("123", "456");
        setupContextMocks();

        validator.isValid(testObject, context);
        
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("Custom message");
        verify(violationBuilder).addPropertyNode("password");
        verify(nodeBuilder).addConstraintViolation();
    }

    private void setupValidator(String field, String fieldToCompare, String message) {
        when(constraintAnnotation.field()).thenReturn(field);
        when(constraintAnnotation.fieldToCompare()).thenReturn(fieldToCompare);
        when(constraintAnnotation.message()).thenReturn(message);
        validator.initialize(constraintAnnotation);
    }

    private void setupContextMocks() {
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(violationBuilder);
        when(violationBuilder.addPropertyNode(anyString())).thenReturn(nodeBuilder);
    }

    public static class TestClass {
        private String password;
        private String confirmPassword;

        public TestClass(String password, String confirmPassword) {
            this.password = password;
            this.confirmPassword = confirmPassword;
        }

        public String getPassword() { return password; }
        public String getConfirmPassword() { return confirmPassword; }
    }
}