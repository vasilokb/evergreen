package aston.lab.bkiserver.mapper

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse
import aston.lab.bkiserver.util.Converter
import org.springframework.stereotype.Component

@Component
class ClientMapper(private val converter: Converter) {

    fun toGenerateResponseClient(client: Client): GenerateCreditHistoryResponse.Client {
        return GenerateCreditHistoryResponse.Client().apply {
            inn = client.INN
            organizationName = client.organization
            requestDate = converter.toXmlDate(client.requestDate)
        }
    }

}