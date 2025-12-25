package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.dto.PayOrderResponseDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface PayOrderDtoMapper {

    @Mapping(target = "bankName", source = "curAcc.bankName")
    @Mapping(target = "bik", source = "curAcc.bik")
    @Mapping(target = "kpp", source = "curAcc.kpp")
    @Mapping(target = "purpose", source = "dealRequest.purpose.description")
    @Mapping(target = "takenAmount", source = "dealRequest.takenAmount")
    @Mapping(target = "curAccId", source = "curAcc.curAccId")
    @Mapping(target = "nameClient", source = "dealRequest.nameClient")
    @Mapping(target = "innClient", source = "dealRequest.innClient")
    @Mapping(target = "ogrnClient", source = "dealRequest.ogrnClient")
    @Mapping(target = "formOwnership", source = "dealRequest.formOwnership.description")
    @Mapping(target = "okvedClient", source = "dealRequest.okvedClient")
    fun toDto(loanDeal: LoanDeal): PayOrderResponseDto
}
