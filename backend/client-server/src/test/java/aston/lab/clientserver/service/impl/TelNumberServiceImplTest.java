package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.TelNumber;
import aston.lab.clientserver.data.repository.TelNumberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульные тестирование TelNumberService")
public class TelNumberServiceImplTest {

    @InjectMocks
    private TelNumberServiceImpl telNumberService;

    @Mock
    private TelNumberRepository telNumberRepository;

    @Test
    @DisplayName("Сохранение телефонного номера")
    public void saveTelNumberTest() {
        TelNumber telNumber = new TelNumber();

        Mockito.when(telNumberRepository.save(telNumber)).thenReturn(any(TelNumber.class));

        telNumberService.saveTelNumber(telNumber);

        verify(telNumberRepository).save(telNumber);
    }

}
