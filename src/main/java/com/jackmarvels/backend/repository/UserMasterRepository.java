package com.jackmarvels.backend.repository;

import com.jackmarvels.backend.entity.UserMaster;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserMasterRepository extends JpaRepository<UserMaster, Long> {

    // @EntityGraph
    // when loading a user for login/auth, we need role immediately
    // @EntityGraph fetches role in one query instead of two(prevents N+1)
    @EntityGraph(attributePaths = {"role"})
    Optional<UserMaster> findByUsername(String username);

    @EntityGraph(attributePaths = {"role"})
    Optional<UserMaster> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Find all users belonging to a specific school
    List<UserMaster> findBySchoolId(Long schoolId);

}
