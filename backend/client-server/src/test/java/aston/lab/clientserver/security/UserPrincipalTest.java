package aston.lab.clientserver.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class UserPrincipalTest {

    @Test
    void shouldReturnCorrectFields() {
        String email = "user@example.com";
        UUID employeeId = UUID.randomUUID();
        Set<SimpleGrantedAuthority> authorities =
                Set.of(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN"));

        UserPrincipal principal = new UserPrincipal(email, employeeId, authorities);

        assertEquals(email, principal.getUsername());
        assertEquals(email, principal.getEmail());
        assertEquals(employeeId, principal.getEmployeeId());
        assertEquals(authorities, principal.getAuthorities());

        assertNull(principal.getPassword(), "Пароль всегда null");
        assertTrue(principal.isAccountNonExpired());
        assertTrue(principal.isAccountNonLocked());
        assertTrue(principal.isCredentialsNonExpired());
        assertTrue(principal.isEnabled());
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly() {
        UUID id = UUID.randomUUID();
        UserPrincipal p1 = new UserPrincipal("test@example.com", id, Set.of());
        UserPrincipal p2 = new UserPrincipal("test@example.com", id, Set.of());

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void toString_ShouldContainKeyFields() {
        UUID id = UUID.randomUUID();
        UserPrincipal principal = new UserPrincipal("someone@example.com", id, Set.of());

        String str = principal.toString();

        assertTrue(str.contains("someone@example.com"));
        assertTrue(str.contains(id.toString()));
    }

}
