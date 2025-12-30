package com.example.gateway.controller.device;

import com.example.gateway.model.response.ApiResponse;
import com.example.gateway.model.dto.DeviceDto;
import com.example.gateway.model.dto.DeviceStatusDto;
import com.example.gateway.model.request.DeviceCreateRequest;
import com.example.gateway.service.device.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DeviceManagementController - REST API for device management
 */
@Slf4j
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceManagementController {

    private final DeviceService deviceService;

    /**
     * Create/Register a new device
     * POST /api/devices
     */
    @PostMapping
    public ResponseEntity<ApiResponse<DeviceDto>> createDevice(
            @Valid @RequestBody DeviceCreateRequest request) {
        try {
            // ✅ FIXED: Include CID in mapping
            DeviceDto dto = DeviceDto.builder()
                    .deviceSn(request.getDeviceSn())
                    .deviceName(request.getDeviceName())
                    .deviceModel(request.getDeviceModel())
                    .deviceType(request.getDeviceType())
                    .manufacturer(request.getManufacturer())
                    .macAddress(request.getMacAddress())
                    .sentryGatewayMac(request.getSentryGatewayMac())
                    .cid(request.getCid())  // ✅ ADD THIS
                    .location(request.getLocation())
                    .ipAddress(request.getIpAddress())
                    .port(request.getPort())
                    .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                    .build();

            DeviceDto created = deviceService.createDevice(dto);
            return ResponseEntity.ok(ApiResponse.success(created, "Device created successfully"));
        } catch (Exception e) {
            log.error("Error creating device", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }


    /**
     * Get all devices
     * GET /api/devices
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DeviceDto>>> listDevices() {
        try {
            List<DeviceDto> devices = deviceService.getAllDevices();
            return ResponseEntity.ok(ApiResponse.success(devices, "Devices retrieved successfully"));
        } catch (Exception e) {
            log.error("Error listing devices", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error(500, e.getMessage()));
        }
    }

    /**
     * Get device by serial number
     * GET /api/devices/{sn}
     */
    @GetMapping("/{sn}")
    public ResponseEntity<ApiResponse<DeviceDto>> getDevice(@PathVariable String sn) {
        try {
            DeviceDto device = deviceService.getDeviceBySN(sn);
            return ResponseEntity.ok(ApiResponse.success(device, "Device retrieved successfully"));
        } catch (Exception e) {
            log.error("Error getting device: {}", sn, e);
            return ResponseEntity.status(404)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * Update device information
     * PUT /api/devices/{sn}
     */
    @PutMapping("/{sn}")
    public ResponseEntity<ApiResponse<DeviceDto>> updateDevice(
            @PathVariable String sn,
            @Valid @RequestBody DeviceCreateRequest request) {
        try {
            // ✅ FIXED: Convert DeviceCreateRequest to DeviceDto
            DeviceDto dto = DeviceDto.builder()
                    .deviceSn(request.getDeviceSn())
                    .deviceName(request.getDeviceName())
                    .macAddress(request.getMacAddress())
                    .sentryGatewayMac(request.getSentryGatewayMac())
                    .enabled(request.getEnabled())
                    .build();

            DeviceDto updated = deviceService.updateDevice(sn, dto);
            return ResponseEntity.ok(ApiResponse.success(updated, "Device updated successfully"));
        } catch (Exception e) {
            log.error("Error updating device: {}", sn, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Delete device
     * DELETE /api/devices/{sn}
     */
    @DeleteMapping("/{sn}")
    public ResponseEntity<ApiResponse<Void>> deleteDevice(@PathVariable String sn) {
        try {
            deviceService.deleteDevice(sn);
            return ResponseEntity.ok(ApiResponse.success(null, "Device deleted successfully"));
        } catch (Exception e) {
            log.error("Error deleting device: {}", sn, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get device status
     * GET /api/devices/{sn}/status
     */
    @GetMapping("/{sn}/status")
    public ResponseEntity<ApiResponse<DeviceStatusDto>> getDeviceStatus(@PathVariable String sn) {
        try {
            // ✅ FIXED: getDeviceStatus now returns DeviceStatusDto directly
            DeviceStatusDto status = deviceService.getDeviceStatus(sn);

            if (status == null) {
                return ResponseEntity.status(404)
                        .body(ApiResponse.notFound("Device status not found"));
            }

            return ResponseEntity.ok(ApiResponse.success(status, "Device status retrieved successfully"));
        } catch (Exception e) {
            log.error("Error getting device status: {}", sn, e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error(500, e.getMessage()));
        }
    }

    /**
     * Get all device statuses
     * GET /api/devices/statuses
     */
    @GetMapping("/statuses")
    public ResponseEntity<ApiResponse<List<DeviceStatusDto>>> getAllDeviceStatuses() {
        try {
            List<DeviceStatusDto> statuses = deviceService.getAllDeviceStatuses();
            return ResponseEntity.ok(ApiResponse.success(statuses, "Device statuses retrieved successfully"));
        } catch (Exception e) {
            log.error("Error getting device statuses", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error(500, e.getMessage()));
        }
    }
}
