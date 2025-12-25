package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.AccountRoleId;
import aston.lab.authorizationserver.data.model.Role;
import aston.lab.authorizationserver.data.repository.RoleRepository;
import aston.lab.authorizationserver.dto.request.AccountCreateRequestDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;


@ExtendWith(MockitoExtension.class)
class AccountRoleBuilderServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private AccountRoleBuilderServiceImpl accountRoleBuilderService;

    private UUID accountId;
    private Account account;
    private Role mainRole;
    private AccountCreateRequestDto accountCreateRequestDto;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        account = Account.builder()
                .id(accountId)
                .login("test@example.com")
                .build();

        mainRole = Role.builder()
                .roleId(1L)
                .name("OPERATOR")
                .isDeleted(false)
                .build();

        accountCreateRequestDto = new AccountCreateRequestDto(
                UUID.randomUUID(),
                "test@example.com",
                1L,
                List.of(2L, 3L)
        );
    }

    @Test
    @DisplayName("Успешное создание основной роли")
    void buildMainRole_ShouldBuildMainRoleCorrectly() {

        AccountRole result = accountRoleBuilderService.buildMainRole(account, mainRole);

        assertNotNull(result);
        assertEquals(new AccountRoleId(accountId, 1L), result.getId());
        assertEquals(account, result.getAccount());
        assertEquals(mainRole, result.getRole());
        assertTrue(result.isDefault());
        assertFalse(result.isDeleted());
        assertNotNull(result.getCreatedAt());
        assertTrue(result.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)) ||
                result.getCreatedAt().isEqual(LocalDateTime.now()));

        verify(roleRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("Создание основной роли с null аккаунтом - должно бросить исключение")
    void buildMainRole_WithNullAccount_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> accountRoleBuilderService.buildMainRole(null, mainRole));
    }

    @Test
    @DisplayName("Создание основной роли с null ролью - должно бросить исключение")
    void buildMainRole_WithNullRole_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> accountRoleBuilderService.buildMainRole(account, null));
    }

    @Test
    @DisplayName("Успешное создание дополнительных ролей")
    void buildAdditionalRoles_ShouldBuildAdditionalRolesCorrectly() {

        Role additionalRole1 = Role.builder().roleId(2L).name("ADMIN").build();
        Role additionalRole2 = Role.builder().roleId(3L).name("MANAGER").build();

        when(roleRepository.findById(2L)).thenReturn(Optional.of(additionalRole1));
        when(roleRepository.findById(3L)).thenReturn(Optional.of(additionalRole2));

        List<AccountRole> result = accountRoleBuilderService.buildAdditionalRoles(account, accountCreateRequestDto);

        assertNotNull(result);
        assertEquals(2, result.size());

        AccountRole firstRole = result.get(0);
        assertEquals(new AccountRoleId(accountId, 2L), firstRole.getId());
        assertEquals(account, firstRole.getAccount());
        assertEquals(additionalRole1, firstRole.getRole());
        assertFalse(firstRole.isDefault());
        assertFalse(firstRole.isDeleted());

        AccountRole secondRole = result.get(1);
        assertEquals(new AccountRoleId(accountId, 3L), secondRole.getId());
        assertEquals(additionalRole2, secondRole.getRole());
        assertFalse(secondRole.isDefault());

        verify(roleRepository).findById(2L);
        verify(roleRepository).findById(3L);
        verify(roleRepository, times(2)).findById(anyLong());
    }

    @Test
    @DisplayName("Создание дополнительных ролей - пустой список additional roles")
    void buildAdditionalRoles_WithEmptyAdditionalRoles_ShouldReturnEmptyList() {

        AccountCreateRequestDto requestWithEmptyRoles = new AccountCreateRequestDto(
                UUID.randomUUID(),
                "test@example.com",
                1L,
                List.of()
        );

        List<AccountRole> result = accountRoleBuilderService.buildAdditionalRoles(account, requestWithEmptyRoles);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(roleRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("Создание дополнительных ролей - роль не найдена, должно бросить исключение")
    void buildAdditionalRoles_WhenRoleNotFound_ShouldThrowException() {

        when(roleRepository.findById(2L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> accountRoleBuilderService.buildAdditionalRoles(account, accountCreateRequestDto));

        assertEquals("Роль с таким id не найдена", exception.getMessage());

        verify(roleRepository).findById(2L);
        verify(roleRepository, never()).findById(3L);
    }

    @Test
    @DisplayName("Создание дополнительных ролей с null DTO - должно бросить исключение")
    void buildAdditionalRoles_WithNullDto_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> accountRoleBuilderService.buildAdditionalRoles(account, null));
    }

    @ParameterizedTest
    @MethodSource("provideRoleIdsForAdditionalRoles")
    @DisplayName("Параметризованный тест - создание дополнительных ролей с разными ID")
    void buildAdditionalRoles_WithDifferentRoleIds_ShouldBuildCorrectly(List<Long> roleIds, int expectedSize) {

        AccountCreateRequestDto requestDto = new AccountCreateRequestDto(
                UUID.randomUUID(),
                "test@example.com",
                1L,
                roleIds
        );

        for (Long roleId : roleIds) {
            Role role = Role.builder().roleId(roleId).name("ROLE_" + roleId).build();
            when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));
        }

        List<AccountRole> result = accountRoleBuilderService.buildAdditionalRoles(account, requestDto);

        assertNotNull(result);
        assertEquals(expectedSize, result.size());

        for (int i = 0; i < expectedSize; i++) {
            AccountRole accountRole = result.get(i);
            assertEquals(roleIds.get(i), accountRole.getId().getRoleId());
            assertFalse(accountRole.isDefault());
        }

        for (Long roleId : roleIds) {
            verify(roleRepository).findById(roleId);
        }
    }

    private static Stream<Arguments> provideRoleIdsForAdditionalRoles() {
        return Stream.of(
                Arguments.of(List.of(2L), 1),
                Arguments.of(List.of(2L, 3L, 4L), 3),
                Arguments.of(List.of(100L, 200L), 2)
        );
    }

    @Test
    @DisplayName("Сравнение основной и дополнительной ролей - разные флаги isDefault")
    void compareMainAndAdditionalRoles_ShouldHaveDifferentDefaultFlags() {

        Role additionalRole = Role.builder().roleId(2L).name("ADMIN").build();
        when(roleRepository.findById(2L)).thenReturn(Optional.of(additionalRole));

        AccountCreateRequestDto requestWithSingleRole = new AccountCreateRequestDto(
                UUID.randomUUID(),
                "test@example.com",
                1L,
                List.of(2L)
        );

        AccountRole mainRoleResult = accountRoleBuilderService.buildMainRole(account, mainRole);
        List<AccountRole> additionalRoles = accountRoleBuilderService.buildAdditionalRoles(account, requestWithSingleRole);

        assertTrue(mainRoleResult.isDefault());
        assertFalse(additionalRoles.get(0).isDefault());
    }

    @Test
    @DisplayName("Комплексная проверка всех свойств основной роли")
    void buildMainRole_ComprehensivePropertyCheck() {

        AccountRole result = accountRoleBuilderService.buildMainRole(account, mainRole);

        assertAll(
                () -> assertEquals(accountId, result.getId().getAccountId()),
                () -> assertEquals(1L, result.getId().getRoleId()),
                () -> assertEquals(account, result.getAccount()),
                () -> assertEquals(mainRole, result.getRole()),
                () -> assertTrue(result.isDefault()),
                () -> assertFalse(result.isDeleted()),
                () -> assertNotNull(result.getCreatedAt())
        );
    }

    @Test
    @DisplayName("Проверка временной метки создания")
    void buildMainRole_ShouldSetCreationTimestamp() {

        LocalDateTime beforeTest = LocalDateTime.now().minusSeconds(1);

        AccountRole result = accountRoleBuilderService.buildMainRole(account, mainRole);

        assertNotNull(result.getCreatedAt());
        assertTrue(result.getCreatedAt().isAfter(beforeTest) ||
                result.getCreatedAt().isEqual(beforeTest));
        assertTrue(result.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)) ||
                result.getCreatedAt().isEqual(LocalDateTime.now()));
    }

}