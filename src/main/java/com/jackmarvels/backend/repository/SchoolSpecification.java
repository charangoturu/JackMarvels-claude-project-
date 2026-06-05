package com.jackmarvels.backend.repository;

import com.jackmarvels.backend.entity.SchoolMaster;
import org.springframework.data.jpa.domain.Specification;

public class SchoolSpecification {
    // Private constructor — utility class, not meant to be instantiated
    private SchoolSpecification() {}

    public static Specification<SchoolMaster> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) return null; // no filter
            return cb.like(
                    cb.lower(root.get("schoolName")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }

    public static Specification<SchoolMaster> hasCity(String city) {
        return (root, query, cb) -> {
            if (city == null || city.isBlank()) return null;
            return cb.like(
                    cb.lower(root.get("city")),
                    "%" + city.toLowerCase() + "%"
            );
        };
    }

    public static Specification<SchoolMaster> hasStatus(SchoolMaster.SchoolStatus status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            return cb.equal(root.get("status"), status);
        };
    }
}
