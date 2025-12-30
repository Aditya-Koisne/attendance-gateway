package com.example.gateway.repo;

import com.example.gateway.entity.PunchEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PunchBatchInserter {

    private static final int BATCH_SIZE = 500;
    private final JdbcTemplate jdbcTemplate;
    private final PunchRepository punchRepo;

    /**
     * ✅ INSERT OR IGNORE method for Hikvision data
     * Prevents duplicates, ignores conflicts
     */
    @Transactional
    public int batchInsertIgnore(List<PunchInsertRow> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }

        String sql = """
                INSERT IGNORE INTO punches 
                (device_sn, emp_code, ts, status, verify_mode, raw_data, retry_count, inout_status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
                """;

        int totalInserted = 0;

        // Process in batches
        for (int i = 0; i < rows.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, rows.size());
            List<PunchInsertRow> batch = rows.subList(i, end);

            List<Object[]> batchArgs = new ArrayList<>();
            for (PunchInsertRow row : batch) {
                batchArgs.add(new Object[]{
                        row.deviceSn,
                        row.empCode,
                        Timestamp.from(row.ts),
                        row.status,
                        row.verifyMode,
                        row.rawData,
                        0,  // retry_count
                        row.inoutStatus
                });
            }

            int[] results = jdbcTemplate.batchUpdate(sql, batchArgs);
            totalInserted += results.length;

            log.info("Batch inserted: {} rows (batch {} of {})",
                    results.length, (i / BATCH_SIZE) + 1, (rows.size() + BATCH_SIZE - 1) / BATCH_SIZE);
        }

        return totalInserted;
    }

    /**
     * Standard batch insert method
     */
    @Transactional
    public int batchInsert(List<PunchEntity> punches) {
        if (punches == null || punches.isEmpty()) {
            return 0;
        }

        String sql = """
                INSERT INTO punches 
                (device_sn, emp_code, ts, status, verify_mode, raw_data, retry_count, inout_status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
                """;

        int totalInserted = 0;

        for (int i = 0; i < punches.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, punches.size());
            List<PunchEntity> batch = punches.subList(i, end);

            List<Object[]> batchArgs = new ArrayList<>();
            for (PunchEntity punch : batch) {
                batchArgs.add(new Object[]{
                        punch.getDeviceSn(),
                        punch.getEmpCode(),
                        Timestamp.from(punch.getTs()),
                        punch.getStatus(),
                        punch.getVerifyMode(),
                        punch.getRawData(),
                        0,  // retry_count
                        punch.getInoutStatus()
                });
            }

            int[] results = jdbcTemplate.batchUpdate(sql, batchArgs);
            totalInserted += results.length;
        }

        return totalInserted;
    }

    /**
     * ✅ PunchInsertRow - Simple data transfer object for batch inserts
     */
    public static class PunchInsertRow {
        public final String deviceSn;
        public final String empCode;
        public final Instant ts;
        public final String status;
        public final String verifyMode;
        public final String rawData;
        public final String externalId;  // Can be used for deduplication
        public final String inoutStatus;

        public PunchInsertRow(
                String deviceSn,
                String empCode,
                java.time.LocalDateTime ts,
                String status,
                String verifyMode,
                String rawData,
                String externalId,
                String inoutStatus
        ) {
            this.deviceSn = deviceSn;
            this.empCode = empCode;
            this.ts = ts.atZone(java.time.ZoneId.systemDefault()).toInstant();
            this.status = status != null ? status : "PENDING";
            this.verifyMode = verifyMode;
            this.rawData = rawData;
            this.externalId = externalId;
            this.inoutStatus = inoutStatus;
        }

        public PunchInsertRow(
                String deviceSn,
                String empCode,
                Instant ts,
                String status,
                String verifyMode,
                String rawData,
                String externalId,
                String inoutStatus
        ) {
            this.deviceSn = deviceSn;
            this.empCode = empCode;
            this.ts = ts;
            this.status = status != null ? status : "PENDING";
            this.verifyMode = verifyMode;
            this.rawData = rawData;
            this.externalId = externalId;
            this.inoutStatus = inoutStatus;
        }
    }
}
