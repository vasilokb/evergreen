package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.RoleController;
import aston.lab.authorizationserver.dto.response.RolesResponseDto;
import aston.lab.authorizationserver.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1.0/role")
@RequiredArgsConstructor
public class RoleControllerImpl implements RoleController {

    private final RoleService roleService;

    @Override
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<RolesResponseDto> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

}
