package com.example.gateway.repo;

import com.example.gateway.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, String> {

    // Find by device_sn
    Optional<DeviceEntity> findByDeviceSn(String deviceSn);

    boolean existsByDeviceSn(String deviceSn);

    Optional<DeviceEntity> findByMacAddress(String macAddress);

    // ✅ ADDED: Count devices by enabled status
    long countByEnabled(boolean enabled);

    // Find all enabled devices
    @Query("SELECT d FROM DeviceEntity d WHERE d.enabled = true")
    List<DeviceEntity> findAllActive();

    // Alternate method - find by device serial number
    @Query("SELECT d FROM DeviceEntity d WHERE d.deviceSn = :deviceSn")
    Optional<DeviceEntity> findByDeviceSerialNumber(String deviceSn);
}
