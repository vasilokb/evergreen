package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.DocumentTemplate
import aston.lab.loandealserver.dto.GetUploadedDealDocumentResponceDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings

@Mapper(componentModel = "spring")
interface DocumentTemplateDtoMapper {
    @Mappings(Mapping(target = "documentId", source = "id"))
    fun toGetUploadedDealDocumentResponceDto(
        documentTemplate: DocumentTemplate
    ): GetUploadedDealDocumentResponceDto
}
