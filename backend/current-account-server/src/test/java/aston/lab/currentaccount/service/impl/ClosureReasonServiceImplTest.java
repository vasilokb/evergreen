package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.model.ClosureReason;
import aston.lab.currentaccount.data.repository.ClosureReasonRepository;
import aston.lab.currentaccount.dto.ClosureReasonDto;
import aston.lab.currentaccount.service.mapper.ClosureReasonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit-тесты для ClosureReasonServiceImplTest")
public class ClosureReasonServiceImplTest {

    @Nested
    @DisplayName("EP 9.13 Тест на извлечение справочной информации о закрытии расчётного счёта")
    class GetAllClosureReason {

        @Mock
        private ClosureReasonRepository closureReasonRepository;

        @Mock
        private ClosureReasonMapper closureReasonMapper;

        @InjectMocks
        private ClosureReasonServiceImpl closureReasonService;

        @Test
        @DisplayName("Получение списка причин закрытия счёта: проверка маппинга и репозитория")
        void getAllClosureReason_shouldReturnMappedDtoList() {

            ClosureReason entity1 = new ClosureReason();
            entity1.setId(1);

            ClosureReason entity2 = new ClosureReason();
            entity2.setId(2);

            ClosureReasonDto dto1 = new ClosureReasonDto();
            ClosureReasonDto dto2 = new ClosureReasonDto();

            List<ClosureReason> entities = List.of(entity1, entity2);
            List<ClosureReasonDto> expectedDtos = List.of(dto1, dto2);

            when(closureReasonRepository.findAll()).thenReturn(entities);
            when(closureReasonMapper.toClosureReasonDto(entity1)).thenReturn(dto1);
            when(closureReasonMapper.toClosureReasonDto(entity2)).thenReturn(dto2);

            List<ClosureReasonDto> actualDtos = closureReasonService.getAllClosureReason();

            assertEquals(expectedDtos, actualDtos);
            verify(closureReasonRepository).findAll();
            verify(closureReasonMapper).toClosureReasonDto(entity1);
            verify(closureReasonMapper).toClosureReasonDto(entity2);
        }

        @Test
        @DisplayName("Обработка пустого списка: проверка корректной работы метода без данных")
        void getAllClosureReason_shouldReturnEmptyList_whenRepositoryIsEmpty() {
            when(closureReasonRepository.findAll()).thenReturn(Collections.emptyList());

            List<ClosureReasonDto> result = closureReasonService.getAllClosureReason();

            assertTrue(result.isEmpty());
            verify(closureReasonRepository).findAll();
            verifyNoInteractions(closureReasonMapper);
        }

        @Test
        @DisplayName("Проверка обработки исключения при сбое репозитория")
        void getAllClosureReason_shouldThrowException_whenRepositoryFails() {
            // given
            when(closureReasonRepository.findAll()).thenThrow(new RuntimeException("DB error"));

            // when & then
            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                closureReasonService.getAllClosureReason();
            });

            assertEquals("DB error", exception.getMessage());
            verify(closureReasonRepository).findAll();
            verifyNoInteractions(closureReasonMapper);
        }

    }

}
