package aston.lab.employeeserver.controller.feign;

import aston.lab.employeeserver.config.FeignAuthConfig;
import aston.lab.employeeserver.dto.AccountDto;
import aston.lab.employeeserver.dto.response.AccountCreateResponseDto;
import aston.lab.employeeserver.dto.response.AccountResponseDto;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "authorization-server-2-0", url = "${services.auth-server.url}", configuration = FeignAuthConfig.class)
public interface AuthorizationClient {

    @GetMapping("/api/auth/health")
    boolean getHealthCheck(@RequestParam(name = "check", defaultValue = "false") Boolean check);

    @GetMapping("/api/auth/v1.0/account")
    List<AccountDto> getAccountsByIds(@RequestParam("ids") List<UUID> ids);

    @PostMapping("/api/auth/v1.0/account")
    AccountCreateResponseDto createEmployeeAccount(@RequestBody AccountResponseDto accountResponseDto);

    @PutMapping("/api/auth/v1.0/account")
    AccountDto updateEmployeeAccount(@RequestBody AccountResponseDto accountResponseDto);

}
