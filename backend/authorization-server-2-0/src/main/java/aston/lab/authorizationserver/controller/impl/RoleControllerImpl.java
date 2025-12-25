package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.RoleController;
import aston.lab.authorizationserver.dto.response.RoleResponseDto;
import aston.lab.authorizationserver.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1.0/role")
public class RoleControllerImpl implements RoleController {

    private final RoleService roleService;

    @Override
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<RoleResponseDto>> getAllRole() {
        return ResponseEntity.ok(roleService.getAllRole());
    }

}
