package aston.lab.employeeserver.mapper;

import aston.lab.employeeserver.data.constant.AccountStatus;
import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeResponseDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EmployeeResponseMapperTest {
    private final EmployeeResponseMapper mapper = Mappers.getMapper(EmployeeResponseMapper.class);

    private final UUID employeeId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID positionId = UUID.fromString("987fcdeb-1234-5678-9abc-def012345678");
    private final Long roleId = 1L;

    @Test
    @DisplayName("Маппинг toEmployeeByIdResponseDto: базовый сценарий")
    void toEmployeeByIdResponseDto_basic() {
        Employee employee = Employee.builder()
                .id(employeeId)
                .deleted(false)
                .position(Position.builder().id(positionId).name("Developer").build())
                .build();

        AccountDto account = AccountDto.builder()
                .accountId(employeeId)
                .email("test@example.com")
                .additionalRoles(List.of(2L, 3L))
                .status(AccountStatus.ACTIVE)
                .build();

        String photoUri = "/photos/test.jpg";

        String employeeIdStr = employeeId.toString();

        EmployeeByIdResponseDto result = mapper.toEmployeeByIdResponseDto(employee, account, photoUri);

        assertEquals(employeeIdStr, result.getEmployeeId());
        assertFalse(result.isDeleted());
        assertEquals("Developer", result.getPosition());
        assertEquals("test@example.com", result.getEmail());
        assertEquals(photoUri, result.getPhotoUri());
    }

    @Test
    @DisplayName("Маппинг toEmployeeUpdateDto: базовый сценарий")
    void toEmployeeUpdateDto_basic() {
        Employee employee = Employee.builder()
                .id(employeeId)
                .position(Position.builder().id(positionId).build())
                .photo(EmployeePhoto.builder().photoData(new byte[]{1, 2, 3}).build())
                .build();

        AccountDto account = AccountDto.builder()
                .accountId(employeeId)
                .email("test@example.com")
                .roleId(roleId)
                .additionalRoles(List.of(2L))
                .build();

        EmployeeUpdateResponseDto.EmployeeUpdateDto result = mapper.toEmployeeUpdateDto(employee, account);

        assertEquals(positionId, result.getPositionId());
        assertEquals(roleId, result.getMainRole());
        assertArrayEquals(new byte[]{1, 2, 3}, result.getFile());
        assertEquals("test@example.com", result.getEmail());
        assertEquals(List.of(2L), result.getAdditionalRoles());
    }

    @Test
    @DisplayName("Маппинг toEmployeeResponseDto: базовый сценарий")
    void toEmployeeResponseDto_basic() {
        Employee employee = Employee.builder()
                .id(employeeId)
                .build();

        AccountDto account = AccountDto.builder()
                .roleId(roleId)
                .build();

        EmployeeResponseDto result = mapper.toEmployeeResponseDto(employee, account);

        assertEquals(employeeId, result.getEmployeeId());
        assertEquals(roleId.toString(), result.getRole());
    }

    @Test
    @DisplayName("Маппинг toEmployeeProfileResponse: базовый сценарий")
    void toEmployeeProfileResponse_basic() {
        Employee employee = Employee.builder()
                .id(employeeId)
                .firstName("Иван")
                .middleName("Иванович")
                .lastName("Иванов")
                .birthday(LocalDate.of(1990, 5, 1))
                .phoneNumber("79123456789")
                .position(Position.builder().name("Developer").build())
                .build();

        AccountDto account = AccountDto.builder()
                .email("ivanov@example.com")
                .roleId(1L)
                .additionalRoles(List.of(2L))
                .build();

        String photoUri = "/photos/test.jpg";

        EmployeeProfileResponseDto result = mapper.toEmployeeProfileResponse(employee, account, photoUri);

        assertEquals(employeeId, result.getEmployeeId());
        assertEquals("Иван", result.getFirstName());
        assertEquals("Иванович", result.getMiddleName());
        assertEquals("Иванов", result.getLastName());
        assertEquals(LocalDate.of(1990, 5, 1), result.getBirthday());
        assertEquals("Developer", result.getPosition());
        assertEquals("ivanov@example.com", result.getEmail());
        assertEquals("79123456789", result.getPhoneNumber());
        assertEquals("1", result.getRole());
        assertEquals(List.of(2L), result.getAdditionalRoles());
        assertEquals(photoUri, result.getPhotoUri());
    }

    @Test
    @DisplayName("Маппинг toEmployeeProfileResponse: null roleId")
    void toEmployeeProfileResponse_nullRole() {
        Employee employee = Employee.builder().id(employeeId).build();
        AccountDto account = AccountDto.builder().roleId(null).build();
        String photoUri = "/photos/test.jpg";

        EmployeeProfileResponseDto result = mapper.toEmployeeProfileResponse(employee, account, photoUri);

        assertNull(result.getRole());
    }

}
