package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.dto.LoanDealAutofillResponseDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface LoanDealAutofillMapper {

    @Mapping(target = "formOwnership", source = "source1.formOwnership")
    @Mapping(
        target = "approvedTermMonths",
        expression = "java(new java.math.BigDecimal(source2.getApprovedTermMonths()))"
    )
    @Mapping(
        target = "termTranche",
        expression = "java(new java.math.BigDecimal(source0.getTermTranche()))"
    )
    @Mapping(target = "curAccId", source = "source0.curAcc.curAccId")
    @Mapping(target = "comment", source = "source0.comment")
    fun toResponseDto(
        source0: LoanDeal,
        source1: DealRequest,
        source2: DealLimit
    ): LoanDealAutofillResponseDto
}
