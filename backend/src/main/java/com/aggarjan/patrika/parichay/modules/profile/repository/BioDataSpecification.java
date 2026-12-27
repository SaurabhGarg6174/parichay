package com.aggarjan.patrika.parichay.modules.profile.repository;

import com.aggarjan.patrika.parichay.modules.profile.dto.BioDataSearchRequest;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public final class BioDataSpecification {

    private BioDataSpecification() {
    }

    private static void addAnyOf(List<Predicate> predicates, CriteriaBuilder cb, List<String> values,
            Function<String, Predicate> match) {
        if (values == null) {
            return;
        }
        var wanted = values.stream().map(String::trim).filter(v -> !v.isEmpty())
                .map(v -> match.apply(v.toLowerCase())).toArray(Predicate[]::new);
        if (wanted.length > 0) {
            predicates.add(cb.or(wanted));
        }
    }

    public static Specification<BioData> buildSearchSpec(BioDataSearchRequest request, String excludeEmail,
            Collection<Long> hiddenIds) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Blocked in either direction
            if (!hiddenIds.isEmpty()) {
                predicates.add(cb.not(root.get("id").in(hiddenIds)));
            }

            // Always filter by ACTIVE status
            predicates.add(cb.equal(root.get("membershipStatus").get("name"), "ACTIVE"));

            // Exclude the requester's own profile
            if (excludeEmail != null) {
                predicates.add(cb.notEqual(root.get("user").get("email"), excludeEmail));
            }

            if (request == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            // Name — partial match (case-insensitive)
            if (request.name() != null && !request.name().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("fullName")),
                        "%" + request.name().toLowerCase() + "%"));
            }

            // Gotra, gender, Manglik status: any of the chosen values (case-insensitive)
            addAnyOf(predicates, cb, request.gotra(),
                    value -> cb.equal(cb.lower(root.get("gotra")), value));
            addAnyOf(predicates, cb, request.gender(),
                    value -> cb.equal(cb.lower(root.get("gender")), value));
            addAnyOf(predicates, cb, request.isManglik(),
                    value -> cb.equal(cb.lower(root.get("isManglik")), value));

            // Education and city: any partial match
            addAnyOf(predicates, cb, request.education(),
                    value -> cb.like(cb.lower(root.get("education")), "%" + value + "%"));
            addAnyOf(predicates, cb, request.city(),
                    value -> cb.like(cb.lower(root.get("familyCity")), "%" + value + "%"));

            // Age range — convert to DOB range
            if (request.minAge() != null) {
                LocalDate maxDob = LocalDate.now().minusYears(request.minAge());
                predicates.add(cb.lessThanOrEqualTo(root.get("dob"), maxDob));
            }
            if (request.maxAge() != null) {
                LocalDate minDob = LocalDate.now().minusYears(request.maxAge() + 1).plusDays(1);
                predicates.add(cb.greaterThanOrEqualTo(root.get("dob"), minDob));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
