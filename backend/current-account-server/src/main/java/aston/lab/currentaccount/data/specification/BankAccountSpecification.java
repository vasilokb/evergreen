package aston.lab.currentaccount.data.specification;

import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.constant.TypeAccount;
import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.ClientAccount;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto;
import aston.lab.currentaccount.dto.BankAccountsInfoWithFilteringRequestDto.SortDirectionEnum;
import aston.lab.currentaccount.util.EntityUtils.BankAccountFields;
import aston.lab.currentaccount.util.EntityUtils.ClientAccountFields;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class BankAccountSpecification {

    public static Specification<BankAccount> filterByParams(BankAccountsInfoWithFilteringRequestDto filters) {
        String accountNumber = filters.getAccountNumber();
        String nameClient = filters.getNameClient();
        String innClient = filters.getInnClient();
        TypeAccount typeAccount = filters.getTypeAccount();
        Status status = filters.getStatus();
        OffsetDateTime openingDateFrom = filters.getOpeningDateFrom();
        OffsetDateTime openingDateTo = filters.getOpeningDateTo();
        OffsetDateTime closingDateFrom = filters.getClosingDateFrom();
        OffsetDateTime closingDateTo = filters.getClosingDateTo();

        String sortBy = filters.getSortBy().getValue();
        SortDirectionEnum sortDirection = filters.getSortDirection();

        return (root, query, cb) -> {

            // Join с клиентом
            Join<BankAccount, ClientAccount> clientJoin = root.join(BankAccountFields.CLIENT_ACCOUNT, JoinType.LEFT);

            List<Predicate> predicates = new ArrayList<>();

            if (typeAccount != null) {
                predicates.add(cb.equal(root.get(BankAccountFields.TYPE_ACCOUNT), typeAccount));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get(BankAccountFields.STATUS), status));
            }

            if (openingDateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(BankAccountFields.OPEN_DATE), openingDateFrom));
            }

            if (openingDateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(BankAccountFields.OPEN_DATE), openingDateTo));
            }

            if (closingDateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(BankAccountFields.CLOSE_DATE), closingDateFrom));
            }

            if (closingDateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(BankAccountFields.CLOSE_DATE), closingDateTo));
            }

            if (accountNumber != null && !accountNumber.isBlank()) {
                predicates.add(cb.like(root.get(BankAccountFields.ACCOUNT_NUMBER), "%" + accountNumber + "%")
                );
            }

            if (nameClient != null && !nameClient.isBlank()) {
                predicates.add(cb.like(cb.lower(clientJoin.get(ClientAccountFields.NAME_CLIENT)),
                        "%" + nameClient.toLowerCase() + "%"));
            }

            if (innClient != null && !innClient.isBlank()) {
                predicates.add(cb.equal(clientJoin.get(ClientAccountFields.INN_CLIENT), innClient));
            }

            Path<?> sortPath;
            if(sortBy.equals(ClientAccountFields.NAME_CLIENT) || sortBy.equals(ClientAccountFields.INN_CLIENT)){
                sortPath = clientJoin.get(sortBy);
            } else {
                sortPath = root.get(sortBy);
            }

            switch (sortDirection) {
                case ASC ->  query.orderBy(cb.asc(sortPath));
                case DESC -> query.orderBy(cb.desc(sortPath));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
