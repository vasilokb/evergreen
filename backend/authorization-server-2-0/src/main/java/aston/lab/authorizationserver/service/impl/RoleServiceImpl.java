package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.response.RoleResponseDto;
import aston.lab.authorizationserver.mapper.RoleMapper;
import aston.lab.authorizationserver.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Override
    public List<RoleResponseDto> getAllRole() {
        List<Role> roles = roleRepository.findAll();
        return roles.stream().map(roleMapper::toRoleResponseDto).toList();
    }

}
