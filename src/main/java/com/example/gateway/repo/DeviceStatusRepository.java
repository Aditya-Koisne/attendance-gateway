package com.example.gateway.repo;

import com.example.gateway.entity.DeviceStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceStatusRepository extends JpaRepository<DeviceStatusEntity, String> {

    // ✅ CORRECTED: Changed 'SerialNumber' to 'DeviceSn'
    Optional<DeviceStatusEntity> findByDeviceSn(String deviceSn);

    // Find all online devices
    List<DeviceStatusEntity> findByOnlineTrue();

    // Find devices by status
    List<DeviceStatusEntity> findByStatus(String status);

    // Find devices that haven't synced recently
    @Query("SELECT ds FROM DeviceStatusEntity ds WHERE ds.lastSync < :thresholdTime")
    List<DeviceStatusEntity> findStaleDevices(Instant thresholdTime);

    // Find healthy devices
    @Query("SELECT ds FROM DeviceStatusEntity ds WHERE ds.online = true AND ds.lastSync > :recentTime")
    List<DeviceStatusEntity> findHealthyDevices(Instant recentTime);

    // Count online devices
    long countByOnlineTrue();

    // Count by status
    long countByStatus(String status);
}
