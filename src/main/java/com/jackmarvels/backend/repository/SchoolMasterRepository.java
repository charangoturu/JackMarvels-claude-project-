package com.jackmarvels.backend.repository;

import com.jackmarvels.backend.entity.SchoolMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolMasterRepository extends JpaRepository<SchoolMaster, Long>,
                                        JpaSpecificationExecutor<SchoolMaster> {

    boolean existsByEmail(String email);

    boolean existsBySchoolCode(String schoolCode);

    // ─── Search by name or city with pagination ────────────
    @Query("""
        SELECT s FROM SchoolMaster s
        WHERE (:name IS NULL OR LOWER(s.schoolName) LIKE LOWER(CONCAT('%', :name, '%')))
        AND   (:city IS NULL OR LOWER(s.city) LIKE LOWER(CONCAT('%', :city, '%')))
        AND   (:status IS NULL OR s.status = :status)
        """)
    Page<SchoolMaster> searchSchools(
            @Param("name") String name,
            @Param("city") String city,
            @Param("status") SchoolMaster.SchoolStatus status,
            Pageable pageable
    );


}
