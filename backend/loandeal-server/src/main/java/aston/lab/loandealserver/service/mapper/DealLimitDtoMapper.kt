package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.dto.LoanDealDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface DealLimitDtoMapper {

    @Mapping(target = "loanDeals", ignore = true) fun toEntity(loanDealDto: LoanDealDto): DealLimit
}
