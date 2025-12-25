package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.ClientUpdateControllerImpl;
import aston.lab.clientserver.dto.response.ClientUpdateResponse;
import aston.lab.clientserver.service.impl.ClientUpdateServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import java.util.NoSuchElementException;
import static aston.lab.clientserver.utility.TestUtils.clientId;
import static aston.lab.clientserver.utility.TestUtils.clientRequestDto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ClientUpdateControllerTest {

    @Mock
    private ClientUpdateServiceImpl clientUpdateService;

    @InjectMocks
    private ClientUpdateControllerImpl clientUpdateController;

    @Test
    void updateClient_Success() {

        when(clientUpdateService.updateClient(clientId, clientRequestDto)).thenReturn(null);

        ResponseEntity<ClientUpdateResponse> responseEntity = clientUpdateController.updateClient(clientId, clientRequestDto);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(new ClientUpdateResponse("Клиент успешно изменен"), responseEntity.getBody());
    }

    @Test
    void updateClient_InternalServerError() {

        when(clientUpdateService.updateClient(clientId, clientRequestDto))
                .thenThrow(new RuntimeException("Что-то пошло не так."));

        assertThrows(RuntimeException.class, ()
                -> clientUpdateController.updateClient(clientId, clientRequestDto),
                "Ожидаемое исключение RuntimeException не было выдано");
    }

    @Test
    void updateClient_BadRequest_InvalidData() {

        when(clientUpdateService.updateClient(clientId, clientRequestDto))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректные параметры запроса"));

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () ->
                clientUpdateController.updateClient(clientId, clientRequestDto),
                "Ожидаемое исключение ResponseStatusException не было выдано");

        assertEquals(HttpStatus.BAD_REQUEST, thrown.getStatusCode());
        assertEquals("Некорректные параметры запроса", thrown.getReason());
    }

    @Test
    void updateClient_NoSuchElementException() {

        when(clientUpdateService.updateClient(clientId, clientRequestDto))
                .thenThrow(new NoSuchElementException("Клиент не найден"));

        assertThrows(NoSuchElementException.class, () ->
                clientUpdateController.updateClient(clientId, clientRequestDto),
                "Ожидаемое исключение NoSuchElementException не было выдано");
    }

}
