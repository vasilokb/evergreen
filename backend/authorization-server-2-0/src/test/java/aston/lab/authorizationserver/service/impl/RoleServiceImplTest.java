package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.response.RoleResponseDto;
import aston.lab.authorizationserver.mapper.RoleMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class RoleServiceImplTest {

    @InjectMocks
    private RoleServiceImpl roleService;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RoleMapper roleMapper;

    @BeforeEach
    void setUp() {

    }

    @Test
    @DisplayName("Удачный тест на получение всех записей")
    void getAllRoleTest_Successful() {
        List<Role> roles = new ArrayList<>() {{
            add(Role.builder().roleId(1L).name("MANAGER").build());
            add(Role.builder().roleId(2L).name("ADMIN").build());
        }};

        List<RoleResponseDto> roleDtos = new ArrayList<>() {{
            add(new RoleResponseDto(1L, "MANAGER"));
            add(new RoleResponseDto(2L, "ADMIN"));
        }};

        when(roleRepository.findAll()).thenReturn(roles);
        when(roleMapper.toRoleResponseDto(roles.get(0))).thenReturn(roleDtos.get(0));
        when(roleMapper.toRoleResponseDto(roles.get(1))).thenReturn(roleDtos.get(1));

        List<RoleResponseDto> answer = roleService.getAllRole();

        Assertions.assertEquals(answer.get(1), roleDtos.get(1));
    }

}
