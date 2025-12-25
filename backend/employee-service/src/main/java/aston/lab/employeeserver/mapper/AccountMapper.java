package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountResponseDto toAccountResponseDto(AccountDto account, UUID employeeId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "roleId", source = "roleData.mainRole")
    void updateAccountResponseDto(@MappingTarget AccountResponseDto accountResponseDto,
                                  EmployeeUpdateRequestDto.RoleData roleData, UUID employeeId, AccountStatus status);

}
