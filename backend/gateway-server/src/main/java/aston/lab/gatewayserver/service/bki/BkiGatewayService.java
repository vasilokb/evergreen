package aston.lab.gatewayserver.service.bki;


import aston.lab.gatewayserver.config.feign.bki.BkiClient;
import aston.lab.gatewayserver.dto.request.bki.BkiRequestDto;
import aston.lab.gatewayserver.dto.request.scoring.ScoringRequestDto;
import aston.lab.gatewayserver.dto.response.bki.BkiResponseDto;
import aston.lab.gatewayserver.dto.response.scoring.ScoringResponseDto;
import aston.lab.gatewayserver.util.GatewayMapper;
import aston.lab.gatewayserver.util.SoapTemplateUtil;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class BkiGatewayService {

    private final BkiClient bkiClient;
    private final GatewayMapper gatewayMapper;
    private final XmlMapper xmlMapper;

    @Value("${bki.soap.template.path}")
    private String creditHistoryTemplatePath;

    public ScoringResponseDto getCreditHistory(ScoringRequestDto request) throws IOException {

        BkiRequestDto bkiRequest = gatewayMapper.scoringRequestToBkiRequest(request);

        String requestXml = xmlMapper.writeValueAsString(bkiRequest);

        String soapRequest = SoapTemplateUtil.loadTemplate(creditHistoryTemplatePath, requestXml);

        String soapResponse = bkiClient.getCreditHistory(soapRequest);

        BkiResponseDto bkiResponse = xmlMapper.readValue(soapResponse, BkiResponseDto.class);

        return gatewayMapper.bkiResponseToScoringResponse(bkiResponse);
    }

}
