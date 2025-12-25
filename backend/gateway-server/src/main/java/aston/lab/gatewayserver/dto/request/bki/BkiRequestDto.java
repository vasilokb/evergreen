package aston.lab.gatewayserver.dto.request.bki;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Builder;

@Builder
@XmlRootElement(name = "client")
@XmlAccessorType(XmlAccessType.FIELD)
public record BkiRequestDto(

        @XmlElement
        String organizationName,

        @XmlElement
        String legalAddress,

        @XmlElement
        String OGRN,

        @XmlElement
        String INN,

        @XmlElement
        String Director,

        @XmlElement
        String contactPhone
) {

}
