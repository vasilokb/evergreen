package aston.lab.authorizationserver.data.repository.spec;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AccountRole;
import aston.lab.authorizationserver.data.model.Employee;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class EmployeeSpecifications {

    public static Specification<Employee> withFilters(List<String> roles, List<String> statuses) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (isNotEmptyList(roles)) {
                Join<Employee, Account> accountJoin = root.join("account", JoinType.LEFT);
                Join<Account, AccountRole> roleJoin = accountJoin.join("accountRoles", JoinType.LEFT);
                Predicate rolePredicate = roleJoin.get("role").get("name").in(roles);
                Predicate onlyDefaultRole = criteriaBuilder.isTrue(roleJoin.get("isDefault"));
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.and(rolePredicate, onlyDefaultRole));
            }

            if (isNotEmptyList(statuses)) {
                predicates = criteriaBuilder.and(predicates, root.get("account").get("status").in(statuses));
            }

            return predicates;
        };
    }

    private static boolean isNotEmptyList(List<?> list) {
        return list != null && !list.isEmpty();
    }

}
