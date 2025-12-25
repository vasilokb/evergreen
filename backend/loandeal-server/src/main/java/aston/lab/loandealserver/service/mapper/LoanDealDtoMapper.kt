package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.dto.ChangeLoanDealStatusRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusResponseDto
import aston.lab.loandealserver.dto.GetInfoLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealsResponseDto
import aston.lab.loandealserver.dto.LoanDealDto
import aston.lab.loandealserver.dto.LoanDealUpdateStatusResponseDto
import aston.lab.loandealserver.dto.SendDealForApprovalResponseDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.springframework.data.domain.Page

@Mapper(componentModel = "spring")
interface LoanDealDtoMapper {

    // пока генерирую, потому что во входных параметрах нет значения
    @Mapping(
        target = "creditNumber",
        expression =
            "java(aston.lab.loandealserver.service.mapper.util.MapperUtil.generateCreditNumber(loanDealDto))"
    )
    @Mapping(target = "createDate", expression = "java(java.time.OffsetDateTime.now())")
    // тоже нет описания, поэтому пока так
    @Mapping(
        target = "closeDate",
        expression =
            "java(java.time.OffsetDateTime.now().plusMonths(loanDealDto.getApprovedTermMonths().longValue()))"
    )
    @Mapping(target = "repayTranche", constant = "Аннуитетный платеж")
    @Mapping(
        target = "status",
        constant = "UNDER_APPROVAL"
    ) // пока генерирую, потому что во входных параметрах нет значения
    @Mapping(target = "managerId", expression = "java(java.util.UUID.randomUUID())")
    // тоже нет описания, поэтому пока так
    @Mapping(target = "agreementStatus", constant = "NOT_AGREED")
    @Mapping(target = "dealRequest", ignore = true)
    @Mapping(target = "dealLimit", ignore = true)
    @Mapping(target = "curAcc", ignore = true)
    @Mapping(target = "curAccountId", expression = "java(java.util.UUID.randomUUID())")
    fun toEntity(loanDealDto: LoanDealDto): LoanDeal

    @Mapping(target = "creditNumber", source = "loanDeal.creditNumber")
    @Mapping(target = "nameClient", source = "dealRequest.nameClient")
    @Mapping(target = "innClient", source = "dealRequest.innClient")
    @Mapping(target = "approvedAmount", source = "dealLimit.approvedAmount")
    @Mapping(target = "takenAmount", source = "dealRequest.takenAmount")
    @Mapping(target = "approvedRate", source = "dealLimit.approvedRate")
    @Mapping(target = "termTranche", source = "loanDeal.termTranche")
    @Mapping(target = "createDate", source = "loanDeal.createDate")
    @Mapping(target = "remainingAmount", source = "dealLimit.remainingAmount")
    fun toLoanDealUpdateStatusResponseDto(loanDeal: LoanDeal): LoanDealUpdateStatusResponseDto

    fun mapAgreementStatus(
        agreementStatus: AgreementStatus?
    ): SendDealForApprovalResponseDto.AgreementStatusEnum? {
        return agreementStatus?.let {
            SendDealForApprovalResponseDto.AgreementStatusEnum.valueOf(it.name)
        }
    }

    fun statusFromEntityToDto(status: Status): ChangeLoanDealStatusResponseDto.StatusEnum

    fun statusFromDtoToEntity(dto: ChangeLoanDealStatusRequestDto.StatusEnum): Status

    @Mappings(
        Mapping(source = "dealRequest.nameClient", target = "nameClient"),
        Mapping(source = "dealRequest.innClient", target = "innClient"),
        Mapping(source = "dealRequest.takenAmount", target = "takenAmount"),
        Mapping(source = "dealLimit.approvedAmount", target = "approvedAmount"),
        Mapping(source = "dealLimit.approvedRate", target = "approvedRate"),
        Mapping(source = "dealLimit.remainingAmount", target = "remainingAmount")
    )
    fun toGetLoanDealResponseDto(loanDeal: LoanDeal): GetLoanDealResponseDto

    @Mappings(
        Mapping(target = "data", source = "content"),
        Mapping(target = "totalItems", source = "totalElements"),
        Mapping(target = "page", source = "number"),
        Mapping(target = "pageSize", source = "size")
    )
    fun toGetLoanDealsResponseDto(page: Page<LoanDeal>): GetLoanDealsResponseDto

    @Mappings(
        Mapping(source = "dealRequest.nameClient", target = "nameClient"),
        Mapping(source = "dealRequest.innClient", target = "innClient"),
        Mapping(source = "dealLimit.approvedAmount", target = "approvedAmount"),
        Mapping(source = "dealLimit.approvedRate", target = "approvedRate"),
        Mapping(source = "dealRequest.takenAmount", target = "takenAmount"),
        Mapping(source = "dealLimit.approvedTermMonths", target = "approvedTermMonths"),
        Mapping(source = "dealRequest.ogrnClient", target = "ogrnClient"),
        Mapping(source = "dealRequest.okvedClient", target = "okvedClient"),
        Mapping(source = "dealRequest.formOwnership", target = "formOwnership"),
        Mapping(source = "curAcc.curAccId", target = "curAccId"),
    )
    fun toLoanDealInfoClientResponseDto(loanDeal: LoanDeal): GetInfoLoanDealResponseDto
}
