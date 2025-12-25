package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.CurAcc
import aston.lab.loandealserver.dto.LoanDealDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface CurAccDtoMapper {

    // заглушки
    @Mapping(target = "bankName", constant = "ПАО EverGreen")
    @Mapping(target = "bik", constant = "044525225")
    @Mapping(target = "kpp", constant = "773601001")
    @Mapping(target = "swiftCode", constant = "EVGRRUMS")
    @Mapping(target = "loanDeals", ignore = true)
    fun toEntity(loanDealDto: LoanDealDto): CurAcc
}
