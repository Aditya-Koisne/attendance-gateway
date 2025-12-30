package com.example.gateway.repo;

import com.example.gateway.entity.PunchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PunchRepository extends JpaRepository<PunchEntity, Long> {

    List<PunchEntity> findByStatus(PunchEntity.PunchStatus status);

    long countByStatus(PunchEntity.PunchStatus status);

    List<PunchEntity> findByDeviceSn(String deviceSn);

    List<PunchEntity> findByEmpId(String empId);

    // Find punches that need retry
    @Query("SELECT p FROM PunchEntity p WHERE p.status = 'DEAD' AND p.nextRetryAt <= :now")
    List<PunchEntity> findPunchesNeedingRetry(@Param("now") Instant now);

    // ✅ FIXED: Add limit parameter
    @Query(value = "SELECT p FROM PunchEntity p WHERE p.status = :status ORDER BY p.createdAt ASC LIMIT :limit")
    List<PunchEntity> findPendingForRetry(
            @Param("status") String status,
            @Param("limit") int limit
    );

    // Find recent errors
    @Query(value = "SELECT p.errorMessage FROM PunchEntity p WHERE p.errorMessage IS NOT NULL ORDER BY p.updatedAt DESC LIMIT :limit")
    List<String> findRecentErrors(@Param("limit") int limit);

    // Find old punches for cleanup
    @Query("SELECT p FROM PunchEntity p WHERE p.status = 'SENT' AND p.createdAt < :cutoffTime")
    List<PunchEntity> findOldSentPunches(@Param("cutoffTime") Instant cutoffTime);

    // ✅ Get last IN/OUT status for employee on specific day
    @Query(value = "SELECT p.inout_status FROM punches p " +
            "WHERE p.device_sn = :deviceSn " +
            "AND p.emp_id = :empId " +
            "AND DATE(p.ts) = :date " +
            "ORDER BY p.ts DESC " +
            "LIMIT 1", nativeQuery = true)
    Optional<String> lastInOutForDay(
            @Param("deviceSn") String deviceSn,
            @Param("empId") String empId,
            @Param("date") LocalDate date
    );
}
