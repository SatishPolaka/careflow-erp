package com.careflow.auth.domain.repository;

import com.careflow.auth.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query("""
        SELECT DISTINCT u FROM User u JOIN u.roles r
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(u.fullName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(COALESCE(u.email,'')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR u.status = :status)
          AND (:roleCode IS NULL OR r.roleCode = :roleCode)
    """)
    Page<User> search(@Param("search") String search,
                      @Param("status") String status,
                      @Param("roleCode") String roleCode,
                      Pageable pageable);

    long countByRoles_RoleCodeAndStatus(String roleCode, String status);
}