package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.FormOwnership;
import aston.lab.clientserver.data.repository.FormOwnershipRepository;
import aston.lab.clientserver.dto.response.FormOwnershipDto;
import aston.lab.clientserver.mapper.FormOwnershipMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульные тестирование FormOwnershipService")
public class FormOwnershipServiceImplTest {

    @InjectMocks
    private FormOwnershipServiceImpl formOwnershipService;

    @Mock
    private FormOwnershipRepository formOwnershipRepository;

    @Mock
    private FormOwnershipMapper formOwnershipConverter;

    @Test
    @DisplayName("Получение всех форм собственности")
    public void findFormOwnershipTest() {
        var formOwnerships = List.of(new FormOwnership(), new FormOwnership());

        when(formOwnershipRepository.findAll()).thenReturn(formOwnerships);
        when(formOwnershipConverter.formOwnershipDto(any(FormOwnership.class))).thenReturn(new FormOwnershipDto());

        var actualFormOwnerships = formOwnershipService.findAllFormOwnerships();

        verify(formOwnershipRepository).findAll();
        verify(formOwnershipConverter, atLeast(2)).formOwnershipDto(any(FormOwnership.class));
        assertThat(actualFormOwnerships.size()).isEqualTo(2);
    }

}
