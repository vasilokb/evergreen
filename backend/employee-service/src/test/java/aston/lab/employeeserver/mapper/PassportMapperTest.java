package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Passport;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.time.LocalDate;
import java.util.UUID;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class PassportMapperTest {

    private final PassportMapper mapper = Mappers.getMapper(PassportMapper.class);

    @Test
    void toPassport_shouldMapAllFieldsCorrectly() {
        CreateEmployeeRequestDto dto = new CreateEmployeeRequestDto();
        dto.setSeries("1234");
        dto.setNumberPass("567890");
        dto.setIssuedBy("ГУ МВД");
        dto.setDivisionCode("770-001");
        dto.setRegistrationAddress("Москва, ул. Ленина, 1");
        dto.setPassIssuedOn(LocalDate.of(2010, 5, 5));

        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());

        Passport passport = mapper.toPassport(dto, employee);

        assertThat(passport)
                .extracting(
                        Passport::getSeries,
                        Passport::getNumber,
                        Passport::getIssuedBy,
                        Passport::getDivisionCode,
                        Passport::getRegistrationAddress,
                        Passport::getPassIssuedOn,
                        Passport::getEmployee,
                        Passport::isDeleted
                )
                .containsExactly(
                        "1234", "567890", "ГУ МВД", "770-001",
                        "Москва, ул. Ленина, 1",
                        LocalDate.of(2010, 5, 5),
                        employee,
                        false
                );

        assertThat(passport.getCreatedAt()).isNotNull();
        assertThat(passport.getUpdatedAt()).isNotNull();
    }

}
