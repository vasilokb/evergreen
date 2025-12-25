package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.dto.response.RoleResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@ExtendWith(MockitoExtension.class)
class RoleMapperImplTest {

    @InjectMocks
    private RoleMapperImpl roleMapper;

    @Test
    void toRoleResponseDto_WithValidRole_ShouldMapCorrectly() {

        Role role = new Role();
        role.setRoleId(1L);
        role.setName("ADMIN");

        RoleResponseDto result = roleMapper.toRoleResponseDto(role);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("ADMIN", result.roleName());
    }

    @Test
    void toRoleResponseDto_WithNullRole_ShouldReturnNull() {

        assertNull(roleMapper.toRoleResponseDto(null));
    }

    @Test
    void toRoleResponseDto_WithRoleHavingNullFields_ShouldMapWithNullValues() {

        Role role = new Role();
        role.setRoleId(null);
        role.setName(null);

        RoleResponseDto result = roleMapper.toRoleResponseDto(role);

        assertNotNull(result);
        assertNull(result.id());
        assertNull(result.roleName());
    }

    @Test
    void toRoleResponseDto_WithOnlyRoleId_ShouldMapCorrectly() {

        Role role = new Role();
        role.setRoleId(2L);

        RoleResponseDto result = roleMapper.toRoleResponseDto(role);

        assertNotNull(result);
        assertEquals(2L, result.id());
        assertNull(result.roleName());
    }

    @Test
    void toRoleResponseDto_WithOnlyRoleName_ShouldMapCorrectly() {

        Role role = new Role();
        role.setName("USER");

        RoleResponseDto result = roleMapper.toRoleResponseDto(role);

        assertNotNull(result);
        assertNull(result.id());
        assertEquals("USER", result.roleName());
    }

}
