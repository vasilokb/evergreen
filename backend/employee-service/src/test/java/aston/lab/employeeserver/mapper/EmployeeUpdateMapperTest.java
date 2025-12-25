package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class EmployeeUpdateMapperTest {

    private final EmployeeUpdateMapper mapper = Mappers.getMapper(EmployeeUpdateMapper.class);
    private final EmployeeResponseMapper employeeResponseMapper = Mappers.getMapper(EmployeeResponseMapper.class);

    @Test
    void updateEmployeeTest() {
        EmployeeUpdateRequestDto.PersonalData personalData = EmployeeUpdateRequestDto.PersonalData.builder()
                .firstName("Иван").middleName("Иванов")
                .lastName("Иванович")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2025, 1, 1))
                .positionId(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6")).deleted(false).build();
        Position position = Position.builder().id(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .name("Тренер").build();
        EmployeePhoto photo = EmployeePhoto.builder().filename("file.jpg")
                .id(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6")).build();
        Employee employee = Employee.builder().id(UUID.fromString("a9b2a5fe-36aa-4fda-b208-63575ae2355e"))
                .createdAt(LocalDateTime.of(2020, 1, 1, 12, 0))
                .firstName("Станислав").phoneNumber("+71234567890").photo(photo).build();

        mapper.updateEmployee(employee, personalData, position);

        assertEquals(UUID.fromString("a9b2a5fe-36aa-4fda-b208-63575ae2355e"), employee.getId());
        assertEquals("+71234567890", employee.getPhoneNumber());
        assertEquals(photo, employee.getPhoto());
        assertEquals(position, employee.getPosition());
        assertThat(employee.getUpdatedAt()).isNotNull();
    }

    @Test
    void toEmployeeUpdateDtoTest() {
        Employee employee = Employee.builder()
                .firstName("Иван").middleName("Иванов")
                .lastName("Иванович")
                .birthday(LocalDate.of(1990, 1, 1))
                .startDate(LocalDate.of(2025, 1, 1))
                .phoneNumber("+71234567890").deleted(false).build();

        EmployeeUpdateResponseDto.EmployeeUpdateDto employeeUpdateDto = employeeResponseMapper.toEmployeeUpdateDto(employee, null);

        assertEquals(employeeUpdateDto.getFirstName(), employee.getFirstName());
        assertEquals(employeeUpdateDto.getMiddleName(), employee.getMiddleName());
        assertEquals(employeeUpdateDto.getBirthday(), employee.getBirthday());
    }

}
