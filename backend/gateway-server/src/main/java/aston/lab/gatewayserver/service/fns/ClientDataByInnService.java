package aston.lab.gatewayserver.service.fns;

import aston.lab.gatewayserver.config.fns.ApiFnsEgrProperties;
import aston.lab.gatewayserver.dto.response.fns.ClientDataByInnResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientDataByInnService {

    private final RestTemplate restTemplate;
    private final ApiFnsEgrProperties apiFnsEgrProperties;

    // Статическая неизменяемая заглушка
    private static final ClientDataByInnResponseDto MOCK_RESPONSE;

    static {
        ClientDataByInnResponseDto.Address address = new ClientDataByInnResponseDto.Address(
                "обл. Челябинская, г. Челябинск, ул. Гагарина, д.9, оф.416"
        );

        ClientDataByInnResponseDto.UlData ulData = new ClientDataByInnResponseDto.UlData(
                "ООО \"КОМПАНИЯ НИКА\"",
                "ОБЩЕСТВО С ОГРАНИЧЕННОЙ ОТВЕТСТВЕННОСТЬЮ \"КОМПАНИЯ НИКА\"",
                address
        );

        MOCK_RESPONSE = new ClientDataByInnResponseDto(List.of(new ClientDataByInnResponseDto.Item(ulData)));
    }

    public ClientDataByInnResponseDto getClientDataByInn(String inn) {

//        Делаем заглушку пока не напишем свой микросервис, т.к. api-fns платный и требует статического внешнего IP
//
//        String url = UriComponentsBuilder.fromUri(URI.create(apiFnsEgrProperties.egrUrl()))
//                .queryParam("req", inn)
//                .queryParam("key", apiFnsEgrProperties.key())
//                .toUriString();
//
//        ClientDataByInnResponseDto response =
//                restTemplate.getForObject(url, ClientDataByInnResponseDto.class);
//
//        if (response == null || response.items() == null || response.items().isEmpty()) {
//            throw new IllegalStateException("От API ФНС не получено данных о ЮЛ по ИНН: " + inn);
//        }

        log.warn("⚠️ Используется заглушка API ФНС для ИНН: {}", inn);

        return MOCK_RESPONSE;
    }

}
