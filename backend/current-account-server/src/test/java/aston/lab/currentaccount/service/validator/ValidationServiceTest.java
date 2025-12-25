package aston.lab.currentaccount.service.validator;

import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.exception.MissingFilterParameterException;
import aston.lab.currentaccount.util.TestUtil;
import aston.lab.currentaccount.util.EntityUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для ValidationService")
class ValidationServiceTest {
    @InjectMocks
    private ValidationService validator;
    @Nested
    @DisplayName("Тесты метода validateFilters")
    class GetAccountsWithFiltering {
        @ParameterizedTest
        @ArgumentsSource(TestUtil.EP_9_2.ParamsWithFilters.class)
        @DisplayName("Не должно выбрасывать исключение, если фильтры корректные")
        void validateFilters_withInvalidFilters_doesNotThrowException(BankAccountsInfoWithFilteringRequestDto filters){
            assertDoesNotThrow(() -> validator.validateFilters(filters));
        }

        @Test
        @DisplayName("Должно выбрасывать MissingFilterParameterException, если все фильтры null")
        void validateFilters_whenAllFiltersNull_throwsMissingFilterParameterException(){
            BankAccountsInfoWithFilteringRequestDto filters = TestUtil.EP_9_2.paramsWithNoFilters();
            assertThrows(MissingFilterParameterException.class, () -> validator.validateFilters(filters));
        }

        @Test
        @DisplayName("Должно установить дефолтное значение в номера страницы, если оно null")
        void validateFilters_withNullPageNumberValue_setDefaultValue(){
            BankAccountsInfoWithFilteringRequestDto filters = TestUtil.EP_9_2.paramsWithNullDefaultParams();
            validator.validateFilters(filters);
            assertEquals(EntityUtils.Pagination.DEFAULT_PAGE_NUMBER, filters.getPageNumber());
            assertEquals(EntityUtils.Pagination.DEFAULT_ACCOUNT_INFO_SORT_BY, filters.getSortBy());
            assertEquals(EntityUtils.Pagination.DEFAULT_SORT_DIRECTION, filters.getSortDirection());
        }
    }

    @Nested
    @DisplayName("Тесты requireNotNullIllegalArgument")
    class RequireNotNullIllegalArgumentTests{

        @Test
        @DisplayName("Должен бросить исключение с указанным сообщением, если проверяемый объект null")
        void requireNotNullIllegalArgument_whenNull_ShouldThrow(){
            String message = "Address should not be null";
            String address = null;
            IllegalArgumentException exception = new IllegalArgumentException(message);
            IllegalArgumentException exception2 =  assertThrows(IllegalArgumentException.class, () ->
                    validator.requireNotNullIllegalArgument(address, message));
            assertEquals(exception.getMessage(), exception2.getMessage());
        }

        @Test
        @DisplayName("Должен молча отработать если объект не null")
        void requireNotNullIllegalArgument_whenNotNull_ShouldComplete(){
            String message = "Address should not be null";
            String address = "178001 26 Kukushkina st., Saint-Petersburg, Russia";
            assertDoesNotThrow(() -> validator.requireNotNullIllegalArgument(address, message));
        }
    }
}