package com.example.gateway.service.device;

import com.example.gateway.entity.DeviceEntity;
import com.example.gateway.entity.DeviceStatusEntity;
import com.example.gateway.model.dto.DeviceDto;
import com.example.gateway.model.dto.DeviceStatusDto;
import com.example.gateway.repo.DeviceRepository;
import com.example.gateway.repo.DeviceStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DeviceService - Manage devices and device status
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceStatusRepository deviceStatusRepository;

    /**
     * Register/Create a new device
     */

    public DeviceDto createDevice(DeviceDto dto) {
        DeviceEntity entity = new DeviceEntity();
        entity.setDeviceSn(dto.getDeviceSn());
        entity.setDeviceName(dto.getDeviceName());
        entity.setDeviceModel(dto.getDeviceModel());
        entity.setDeviceType(dto.getDeviceType());
        entity.setManufacturer(dto.getManufacturer());
        entity.setMacAddress(dto.getMacAddress());
        entity.setSentryGatewayMac(dto.getSentryGatewayMac());
        entity.setCid(dto.getCid());  // ✅ ADD THIS
        entity.setLocation(dto.getLocation());
        entity.setIpAddress(dto.getIpAddress());
        entity.setPort(dto.getPort());
        entity.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        entity.setStatus("ACTIVE");

        DeviceEntity saved = deviceRepository.save(entity);
        log.info("Created device: {} with CID: {}", saved.getDeviceSn(), saved.getCid());

        return mapToDto(saved);
    }



    private DeviceDto mapToDto(DeviceEntity entity) {
        return DeviceDto.builder()
                .deviceSn(entity.getDeviceSn())
                .deviceName(entity.getDeviceName())
                .deviceModel(entity.getDeviceModel())
                .deviceType(entity.getDeviceType())
                .manufacturer(entity.getManufacturer())
                .macAddress(entity.getMacAddress())
                .sentryGatewayMac(entity.getSentryGatewayMac())
                .cid(entity.getCid())  // ✅ ADD THIS
                .location(entity.getLocation())
                .ipAddress(entity.getIpAddress())
                .port(entity.getPort())
                .enabled(entity.getEnabled())
                .lastSync(entity.getLastSync())
                .status(entity.getStatus())
                .online(entity.getOnline())
                .isOnline(entity.getIsOnline())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }


    /**
     * Get device by Serial Number
     */
    public DeviceDto getDeviceBySN(String deviceSn) {  // ✅ FIXED parameter name
        DeviceEntity entity = deviceRepository.findByDeviceSn(deviceSn)  // ✅ FIXED
                .orElseThrow(() -> new RuntimeException("Device not found: " + deviceSn));
        return mapToDto(entity);
    }

    /**
     * Update device information
     */
    public DeviceDto updateDevice(String deviceSn, DeviceDto dto) {  // ✅ FIXED parameter name
        DeviceEntity entity = deviceRepository.findByDeviceSn(deviceSn)  // ✅ FIXED
                .orElseThrow(() -> new RuntimeException("Device not found: " + deviceSn));

        entity.setDeviceName(dto.getDeviceName());  // ✅ FIXED
        entity.setMacAddress(dto.getMacAddress());
        entity.setSentryGatewayMac(dto.getSentryGatewayMac());  // ✅ FIXED
        entity.setEnabled(dto.getEnabled());

        DeviceEntity saved = deviceRepository.save(entity);
        log.info("Updated device: {}", saved.getDeviceSn());

        return mapToDto(saved);
    }

    /**
     * Delete device
     */
    public void deleteDevice(String deviceSn) {  // ✅ FIXED parameter name
        deviceRepository.deleteById(deviceSn);
        log.info("Deleted device: {}", deviceSn);
    }

    /**
     * Get all devices
     */
    public List<DeviceDto> getAllDevices() {
        return deviceRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get only active/enabled devices
     */
    public List<DeviceDto> getActiveDevices() {
        return deviceRepository.findAllActive()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get device status by device_sn
     */
    public DeviceStatusDto getDeviceStatus(String deviceSn) {  // ✅ FIXED parameter name
        DeviceStatusEntity status = deviceStatusRepository.findById(deviceSn).orElse(null);
        return status != null ? mapStatusToDto(status) : null;
    }

    /**
     * Update device online status
     */
    public void updateDeviceStatus(String deviceSn, boolean online) {  // ✅ FIXED parameter name
        DeviceStatusEntity status = deviceStatusRepository.findById(deviceSn)
                .orElseGet(() -> DeviceStatusEntity.builder()
                        .deviceSn(deviceSn)  // ✅ FIXED
                        .build());

        status.setOnline(online);
        status.setLastSync(Instant.now());
        status.setOnlineStatus(online ? "ONLINE" : "OFFLINE");

        deviceStatusRepository.save(status);
    }

    /**
     * Record a punch event (update device status)
     */
    public void recordPunch(String deviceSn) {  // ✅ FIXED parameter name
        DeviceStatusEntity status = deviceStatusRepository.findById(deviceSn)
                .orElseGet(() -> DeviceStatusEntity.builder()
                        .deviceSn(deviceSn)  // ✅ FIXED
                        .build());

        status.setOnline(true);
        status.setLastSync(Instant.now());
        status.setPunchCount((status.getPunchCount() != null ? status.getPunchCount() : 0) + 1);

        deviceStatusRepository.save(status);
    }

    /**
     * Get all device statuses
     */
    public List<DeviceStatusDto> getAllDeviceStatuses() {
        return deviceStatusRepository.findAll()
                .stream()
                .map(this::mapStatusToDto)
                .collect(Collectors.toList());
    }



    private DeviceStatusDto mapStatusToDto(DeviceStatusEntity entity) {
        return DeviceStatusDto.builder()
                .deviceSn(entity.getDeviceSn())  // ✅ FIXED
                .deviceName(entity.getDeviceName())
                .status(entity.getStatus())
                .online(entity.getOnline())
                .onlineStatus(entity.getOnlineStatus())
                .lastHeartbeat(entity.getLastHeartbeat())
                .lastSync(entity.getLastSync())
                .syncCount(entity.getSyncCount())
                .errorCount(entity.getErrorCount())
                .lastError(entity.getLastError())
                .cpuUsage(entity.getCpuUsage())
                .memoryUsage(entity.getMemoryUsage())
                .diskUsage(entity.getDiskUsage())
                .networkStatus(entity.getNetworkStatus())
                .punchCount(entity.getPunchCount())
                .pendingPunches(entity.getPendingPunches())
                .successRate(entity.calculateSuccessRate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
