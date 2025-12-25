package aston.lab.currentaccount.integration.client.service;

import aston.lab.currentaccount.integration.client.dto.ClientInfoDto;

import java.util.UUID;

public interface ClientService {
    /**
     * <p>Получить информацию о клиенте</p>
     *
     * @param clientId id клиента
     * @return ClientInfoDto информаци о клиенте имя, инн, огрн
     *
     * <p><b>Коды ответов:</b></p>
     * <ul>
     *     <li><b>200</b> — успешно</li>
     *     <li><b>400</b> — некорректный запрос</li>
     *     <li><b>404</b> — не найдено</li>
     *     <li><b>500</b> — внутренняя ошибка сервера</li>
     * </ul>
     */
    ClientInfoDto getClientInfo(UUID clientId);
}
