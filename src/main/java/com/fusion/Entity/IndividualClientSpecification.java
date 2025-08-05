package com.fusion.Entity;

import com.fusion.Dtos.IndividualClientFilterRequest;
import com.fusion.Entity.IndividualClient;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;

public class IndividualClientSpecification {

    public static Specification<IndividualClient> getClients(IndividualClientFilterRequest request) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            // searchBy: match on firstName, middleName, lastName or phone (if you have phone field mapped)
            if (request.getSearchBy() != null && !request.getSearchBy().isBlank()) {
                String searchValue = "%" + request.getSearchBy().toLowerCase() + "%";

                Predicate nameMatch = cb.or(
                        cb.like(cb.lower(root.get("firstName")), searchValue),
                        cb.like(cb.lower(root.get("middleName")), searchValue),
                        cb.like(cb.lower(root.get("lastName")), searchValue)
                );

                predicate = cb.and(predicate, nameMatch);
            }

            // Filter by assignedTo (Users.id)
            if (request.getAssignedTo() != null) {
                Join<IndividualClient, Users> userJoin = root.join("assignedTo", JoinType.LEFT);
                predicate = cb.and(predicate, cb.equal(userJoin.get("id"), request.getAssignedTo()));
            }

            // Filter by clientStatus
            if (request.getClientStatus() != null) {
                predicate = cb.and(predicate, cb.equal(root.get("clientStatus"), request.getClientStatus()));
            }

            return predicate;
        };
    }
}
