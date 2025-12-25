package aston.lab.gatewayserver.service.widget;

import aston.lab.gatewayserver.dto.response.widget.rates.CurrencyRateDto;
import aston.lab.gatewayserver.dto.response.widget.rates.ExchangeRatesResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CurrencySoapService {

    private static final List<String> FILTER_CODES = List.of("USD", "EUR", "GBP", "CNY", "KZT", "BYN");

    @Value("${cbr.soap.url}")
    private String soapUrl;

    public ExchangeRatesResponseDto getRatesByDate(LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
            log.debug("Дата не указана. Используем текущую: {}", date);
        }

        try {
            String soapRequest = buildSoapRequest(date);
            String soapResponse = sendSoapRequest(soapRequest);
            return parseSoapResponse(soapResponse, date);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при получении курсов валют", e);
        }
    }

    private String buildSoapRequest(LocalDate date) {
        String formattedDate = date.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String request = String.format(
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                        "<soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                        "               xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"\n" +
                        "               xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
                        "  <soap:Body>\n" +
                        "    <GetCursOnDate xmlns=\"http://web.cbr.ru/\">\n" +
                        "      <On_date>%s</On_date>\n" +
                        "    </GetCursOnDate>\n" +
                        "  </soap:Body>\n" +
                        "</soap:Envelope>",
                formattedDate
        );

        log.debug("SOAP Request сформирован:\n{}", request);
        return request;
    }

    private String sendSoapRequest(String xml) throws IOException {
        URL url = new URL(soapUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        connection.setRequestProperty("SOAPAction", "http://web.cbr.ru/GetCursOnDate");
        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(10000);

        try (OutputStream os = connection.getOutputStream()) {
            os.write(xml.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = connection.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            try (InputStream errorStream = connection.getErrorStream()) {
                if (errorStream != null) {
                    String errorResponse = new String(errorStream.readAllBytes(), StandardCharsets.UTF_8);
                    log.error("Ответ сервера с ошибкой {}: {}", responseCode, errorResponse);
                }
                throw new IOException("Ошибка HTTP: " + responseCode);
            }
        }

        try (InputStream is = connection.getInputStream()) {
            String response = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            log.debug("SOAP Response получен:\n{}", response);
            return response;
        } finally {
            connection.disconnect();
        }
    }

    private ExchangeRatesResponseDto parseSoapResponse(String response, LocalDate date) throws Exception {
        Map<String, CurrencyRateDto> rates = new HashMap<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();

        // Парсим SOAP-ответ
        response = response.trim().replaceFirst("^\uFEFF", "");
        Document doc = builder.parse(new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));
        doc.getDocumentElement().normalize();

        // Ищем GetCursOnDateResult
        NodeList resultList = doc.getElementsByTagNameNS("http://web.cbr.ru/", "GetCursOnDateResult");
        if (resultList.getLength() == 0) {
            throw new RuntimeException("Нет GetCursOnDateResult в SOAP-ответе");
        }

        // Извлекаем ValuteData
        NodeList valuteDataList = doc.getElementsByTagName("ValuteData");
        if (valuteDataList.getLength() == 0) {
            throw new RuntimeException("Нет ValuteData в SOAP-ответе");
        }

        Element valuteData = (Element) valuteDataList.item(0);
        NodeList valuteList = valuteData.getElementsByTagName("ValuteCursOnDate");

        for (int i = 0; i < valuteList.getLength(); i++) {
            Element valute = (Element) valuteList.item(i);
            String code = getTagValue(valute, "VchCode");
            if (FILTER_CODES.contains(code)) {
                try {
                    String name = getTagValue(valute, "Vname").trim();
                    int vnom = Integer.parseInt(getTagValue(valute, "Vnom"));
                    BigDecimal vcurs = new BigDecimal(getTagValue(valute, "Vcurs").replace(',', '.'));

                    CurrencyRateDto rate = new CurrencyRateDto(code, name, vnom, vcurs);
                    rates.put(code, rate);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Ошибка парсинга данных для валюты  " + code, e);
                }
            }
        }

        if (rates.isEmpty()) {
            throw new RuntimeException("Нет валют за дату: " + date);
        }

        // Сортируем по нужному порядку
        List<CurrencyRateDto> orderedRates = new ArrayList<>();
        for (String code : FILTER_CODES) {
            CurrencyRateDto r = rates.get(code);
            if (r != null) orderedRates.add(r);
        }

        return new ExchangeRatesResponseDto(
                date.atStartOfDay(ZoneOffset.UTC).toInstant().toString(),
                "RUB",
                orderedRates,
                Instant.now().toString()
        );
    }

    private String getTagValue(Element element, String tagName) {
        NodeList nodeList = element.getElementsByTagName(tagName);
        return nodeList.getLength() > 0 ? nodeList.item(0).getTextContent() : "";
    }

}
