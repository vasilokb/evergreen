package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.ResetCodeProperties;
import aston.lab.authorizationserver.data.model.ResetCode;
import aston.lab.authorizationserver.data.repository.ResetCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResetCodeServiceImplTest {

    @Mock
    private ResetCodeRepository resetCodeRepository;

    @Mock
    private ResetCodeProperties resetCodeProperties;

    @InjectMocks
    private ResetCodeServiceImpl resetCodeService;

    private String email;
    private String code;
    private long expirationSeconds;

    @BeforeEach
    void setUp() {
        email = "test@example.com";
        code = "123456";
        expirationSeconds = 300L;
    }

    @Test
    @DisplayName("Успешное сохранение кода сброса")
    void saveResetCode_ShouldSaveWithCorrectExpiration() {

        when(resetCodeProperties.getExpiration()).thenReturn(expirationSeconds);

        LocalDateTime expectedExpiredAt = LocalDateTime.now().plusSeconds(expirationSeconds);

        ArgumentCaptor<ResetCode> resetCodeCaptor = ArgumentCaptor.forClass(ResetCode.class);

        resetCodeService.saveResetCode(email, code);

        verify(resetCodeProperties).getExpiration();
        verify(resetCodeRepository).save(resetCodeCaptor.capture());

        ResetCode capturedResetCode = resetCodeCaptor.getValue();
        assertNotNull(capturedResetCode);
        assertEquals(email, capturedResetCode.getEmail());
        assertEquals(code, capturedResetCode.getCode());
        assertNotNull(capturedResetCode.getExpiredAt());

        assertTrue(capturedResetCode.getExpiredAt().isAfter(LocalDateTime.now().plusSeconds(expirationSeconds - 1)));
        assertTrue(capturedResetCode.getExpiredAt().isBefore(LocalDateTime.now().plusSeconds(expirationSeconds + 1)));
    }

    @Test
    @DisplayName("Успешное удаление кода сброса")
    void deleteResetCode_ShouldCallRepositoryWithCorrectParameters() {

        resetCodeService.deleteResetCode(email, code);

        verify(resetCodeRepository).deleteByEmailAndCode(email, code);
    }

    @Test
    @DisplayName("Сохранение кода с пустыми параметрами")
    void saveResetCode_WithEmptyParameters_ShouldSaveWithEmptyValues() {

        String emptyEmail = "";
        String emptyCode = "";
        when(resetCodeProperties.getExpiration()).thenReturn(expirationSeconds);

        resetCodeService.saveResetCode(emptyEmail, emptyCode);

        verify(resetCodeRepository).save(any(ResetCode.class));

        ArgumentCaptor<ResetCode> resetCodeCaptor = ArgumentCaptor.forClass(ResetCode.class);
        verify(resetCodeRepository).save(resetCodeCaptor.capture());

        ResetCode capturedResetCode = resetCodeCaptor.getValue();
        assertEquals(emptyEmail, capturedResetCode.getEmail());
        assertEquals(emptyCode, capturedResetCode.getCode());
    }

    @Test
    @DisplayName("Удаление кода с пустыми параметрами")
    void deleteResetCode_WithEmptyParameters_ShouldDeleteWithEmptyValues() {

        String emptyEmail = "";
        String emptyCode = "";

        resetCodeService.deleteResetCode(emptyEmail, emptyCode);

        verify(resetCodeRepository).deleteByEmailAndCode(emptyEmail, emptyCode);
    }

    @Test
    @DisplayName("Сохранение кода - проверка времени истечения из свойств")
    void saveResetCode_ShouldUseExpirationFromProperties() {

        long customExpiration = 600L;
        when(resetCodeProperties.getExpiration()).thenReturn(customExpiration);

        ArgumentCaptor<ResetCode> resetCodeCaptor = ArgumentCaptor.forClass(ResetCode.class);


        resetCodeService.saveResetCode(email, code);


        verify(resetCodeProperties).getExpiration();
        verify(resetCodeRepository).save(resetCodeCaptor.capture());

        ResetCode capturedResetCode = resetCodeCaptor.getValue();
        LocalDateTime expectedExpiredAt = LocalDateTime.now().plusSeconds(customExpiration);

        assertTrue(capturedResetCode.getExpiredAt().isAfter(expectedExpiredAt.minusSeconds(1)));
        assertTrue(capturedResetCode.getExpiredAt().isBefore(expectedExpiredAt.plusSeconds(1)));
    }

}
