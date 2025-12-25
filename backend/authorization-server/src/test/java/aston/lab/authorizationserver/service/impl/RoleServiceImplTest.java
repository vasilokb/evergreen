package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.response.RoleDto;
import aston.lab.authorizationserver.dto.response.RolesResponseDto;
import aston.lab.authorizationserver.mapper.RoleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    @Mock
    private RoleMapper roleMapper;

    @Test
    void getAllRolesTest() {
        Role role1 = Role.builder()
                .roleId(372036854775807L)
                .name("ADMIN")
                .build();
        Role role2 = Role.builder()
                .roleId(674527895412984L)
                .name("OPERATOR")
                .build();
        List<Role> roles = List.of(role1, role2);

        var roleDto1 = new RoleDto("372036854775807", "ADMIN");
        var roleDto2 = new RoleDto("674527895412984", "OPERATOR");
        List<RoleDto> roleDtoList = List.of(roleDto1, roleDto2);
        var expectedResponseDto = new RolesResponseDto(roleDtoList);

        when(roleRepository.findAll()).thenReturn(roles);
        when(roleMapper.toRoleDtoList(roles)).thenReturn(roleDtoList);

        RolesResponseDto actualResponseDto = roleService.getAllRoles();

        verify(roleRepository, times(1)).findAll();
        assertEquals(expectedResponseDto, actualResponseDto);
    }

}
