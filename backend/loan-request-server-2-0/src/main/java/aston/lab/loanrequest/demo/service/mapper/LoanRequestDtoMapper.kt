package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.SubRequest
import aston.lab.loanrequest.dto.*

import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.Named
import org.springframework.data.domain.Page
import java.time.LocalDate
import java.time.OffsetDateTime

@Mapper
abstract class LoanRequestDtoMapper {

    @Mapping(target = "requestId", ignore = true)
    @Mapping(
        target = "mainRequestId",
        expression = "java(aston.lab.loanrequest.demo.util.MapperUtil.generateMainRequestId())"
    )
    @Mapping(target = "createDate", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(source = "dto.clientId", target = "clientId")
    @Mapping(source = "dto.nameClient", target = "nameClient")
    @Mapping(source = "dto.formOwnership", target = "formOwnership", qualifiedByName = ["formOwnershipConverter"])
    @Mapping(source = "dto.innClient", target = "innClient")
    @Mapping(source = "dto.ogrnClient", target = "ogrnClient")
    @Mapping(source = "dto.okvedClient", target = "okvedClient")
    @Mapping(source = "dto.termMonths", target = "termMonths")
    @Mapping(source = "dto.amount", target = "amount")
    @Mapping(source = "pledge", target = "pledge")
    @Mapping(source = "purpose", target = "purpose")
    @Mapping(source = "dto.comment", target = "comment")
    @Mapping(source = "dto.managerId", target = "managerId")
    abstract fun toEntity(
        dto: LoanRequestDto,
        pledge: LoanPledge,
        purpose: LoanPurpose,
    ): LoanRequest

    fun toLoanRequestInfoResponseDto(entity: LoanRequest, hasSubRequests: Boolean): LoanRequestInfoResponseDto {
        val status = entity.status?.name?.let {
            LoanRequestInfoResponseDto.Status.forValue(it)
        } ?: throw IllegalStateException("Статус не установлен для заявки ${entity.requestId}")
        return LoanRequestInfoResponseDto(
            entity.requestId!!,
            entity.amount.toInt(),
            entity.termMonths.toInt(),
            entity.purpose.description,
            entity.pledge.description,
            entity.nameClient,
            entity.formOwnership.description,
            entity.innClient,
            entity.ogrnClient,
            entity.okvedClient,
            hasSubRequests,
            status,
           entity.mainRequestId,
            entity.comment
        )
    }

    fun mapToLoanRequestUnderReviewResponseDto(entity: LoanRequest): LoanRequestUnderReviewResponseDto {
        return LoanRequestUnderReviewResponseDto(
            entity.requestId,
            entity.status?.name
        )
    }

    @Named("formOwnershipConverter")
    protected fun formOwnershipValueToEnum(formOwnership: String): FormOwnership {
        return FormOwnership.fromValue(formOwnership)
    }


    @Mappings(
        Mapping(target = "data", source = "content"),
        Mapping(target = "totalItems", source = "totalElements"),
        Mapping(target = "page", expression = "java(page.getNumber() + 1)"),
        Mapping(target = "pageSize", source = "size")
    )
    abstract fun toGetLoanRequestPageResponseDto(page: Page<LoanRequest>): PaginationLoanRequestResponseDto

    @Mapping(target = "statusId", source = "status.id")
    @Mapping(target = "purposeId", source = "purpose.id")
    abstract fun mapLoanRequestToDto(loanRequest: LoanRequest): ResponseDataLoanRequestFilterAndPage

    fun mapOffsetDateTimeToLocalDate(date: OffsetDateTime?): LocalDate? = date?.toLocalDate()

    @Mapping(target = "nameClient", source = "subRequest.mainRequest.nameClient")
    @Mapping(target = "innClient", source = "subRequest.mainRequest.innClient")
    abstract fun toSubRequestItemResponseDto(subRequest: SubRequest): SubRequestItemResponseDto

}
