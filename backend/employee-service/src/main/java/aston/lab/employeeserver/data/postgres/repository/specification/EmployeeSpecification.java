package aston.lab.employeeserver.data.postgres.repository.specification;

import aston.lab.employeeserver.data.postgres.model.Employee;
import org.springframework.data.jpa.domain.Specification;

public class EmployeeSpecification {

    public static Specification<Employee> hasLastName(String lastName) {
        return (root, query, cb) -> lastName == null ? null :
                cb.equal(root.get("lastName"), lastName);
    }

    public static Specification<Employee> hasRole(String role) {
        return (root, query, cb) -> {
            if (role == null || role.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("role"), role);
        };
    }

    public static Specification<Employee> hasStatus(String status) {
        return (root, query, cb) -> {
            if (status == null || status.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(root.get("status"), status);
        };
    }

}
