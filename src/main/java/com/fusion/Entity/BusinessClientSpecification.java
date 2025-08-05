package com.fusion.Entity;

import com.fusion.Dtos.BusinessClientFilterRequest;
import com.fusion.Dtos.IndividualClientFilterRequest;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class BusinessClientSpecification {

    public static Specification<BusinessClient> getClients(BusinessClientFilterRequest request) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (request.getSearchBy() != null && !request.getSearchBy().isBlank()) {
                String searchValue = "%" + request.getSearchBy().toLowerCase() + "%";

                Predicate nameMatch = cb.or(
                        cb.like(cb.lower(root.get("companyName")), searchValue)
                );

                predicate = cb.and(predicate, nameMatch);
            }

            // Filter by assignedTo (Users.id)
           if (request.getAssignedTo() != null) {
                Join<BusinessClient, Users> userJoin = root.join("assignedTo", JoinType.LEFT);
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
