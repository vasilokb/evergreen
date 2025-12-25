package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.time.LocalDate;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = Mappers.getMapper(EmployeeMapper.class);

    @Test
    void toEmployee_shouldMapAllFieldsCorrectly() {
        CreateEmployeeRequestDto dto = new CreateEmployeeRequestDto();
        dto.setFirstName("Anna");
        dto.setMiddleName("V.");
        dto.setLastName("Ivanova");
        dto.setBirthday(String.valueOf(LocalDate.of(1990, 1, 1)));
        dto.setStartDate(String.valueOf(LocalDate.of(2020, 6, 15)));
        dto.setPhoneNumber("+79999999999");

        Position position = new Position();
        position.setId(UUID.randomUUID());

        Employee manager = new Employee();
        manager.setId(UUID.randomUUID());

        Employee employee = mapper.toEmployee(dto, position, manager);

        assertThat(employee)
                .extracting(
                        Employee::getFirstName,
                        Employee::getMiddleName,
                        Employee::getLastName,
                        Employee::getBirthday,
                        Employee::getStartDate,
                        Employee::getPhoneNumber,
                        Employee::getPosition,
                        Employee::getManager,
                        Employee::getDeleted
                )
                .containsExactly(
                        "Anna", "V.", "Ivanova",
                        LocalDate.of(1990, 1, 1),
                        LocalDate.of(2020, 6, 15),
                        "+79999999999",
                        position,
                        manager,
                        false
                );

        assertThat(employee.getCreatedAt()).isNotNull();
        assertThat(employee.getUpdatedAt()).isNotNull();
    }

}
