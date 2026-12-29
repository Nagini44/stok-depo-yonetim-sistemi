package com.stokdepo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLWarning;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class StockMovementService {

    private static final Logger log = LoggerFactory.getLogger(StockMovementService.class);

    private final JdbcTemplate jdbcTemplate;

    public StockMovementService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> recordStockEntry(Integer productId, Integer warehouseId, Integer userId,
                                         Integer supplierId, Integer quantity, String note) {
        try {
            List<String> notices = jdbcTemplate.execute((ConnectionCallback<List<String>>) conn -> {
                conn.clearWarnings();
                try (PreparedStatement ps = conn.prepareStatement("CALL sp_stock_entry(?, ?, ?, ?, ?, ?)")) {
                    ps.setObject(1, productId, Types.INTEGER);
                    ps.setObject(2, warehouseId, Types.INTEGER);
                    ps.setObject(3, userId, Types.INTEGER);
                    if (supplierId == null) {
                        ps.setNull(4, Types.INTEGER);
                    } else {
                        ps.setInt(4, supplierId);
                    }
                    ps.setObject(5, quantity, Types.INTEGER);
                    if (note == null || note.isBlank()) {
                        ps.setNull(6, Types.VARCHAR);
                    } else {
                        ps.setString(6, note);
                    }
                    ps.execute();
                    return collectWarnings(ps, conn);
                }
            });
            logNotices("STOK GİRİŞİ", notices);
            return notices != null ? notices : List.of();
        } catch (DataAccessException ex) {
            String msg = extractPgMessage(ex);
            log.warn("[PROCEDURE] sp_stock_entry engelledi -> {}", msg);
            throw new IllegalStateException(msg, ex);
        }
    }

    public List<String> recordStockExit(Integer productId, Integer warehouseId, Integer userId,
                                        Integer quantity, String note) {
        try {
            List<String> notices = jdbcTemplate.execute((ConnectionCallback<List<String>>) conn -> {
                conn.clearWarnings();
                try (PreparedStatement ps = conn.prepareStatement("CALL sp_stock_exit(?, ?, ?, ?, ?)")) {
                    ps.setObject(1, productId, Types.INTEGER);
                    ps.setObject(2, warehouseId, Types.INTEGER);
                    ps.setObject(3, userId, Types.INTEGER);
                    ps.setObject(4, quantity, Types.INTEGER);
                    if (note == null || note.isBlank()) {
                        ps.setNull(5, Types.VARCHAR);
                    } else {
                        ps.setString(5, note);
                    }
                    ps.execute();
                    return collectWarnings(ps, conn);
                }
            });
            logNotices("STOK ÇIKIŞI", notices);
            return notices != null ? notices : List.of();
        } catch (DataAccessException ex) {
            String msg = extractPgMessage(ex);
            log.warn("[PROCEDURE] sp_stock_exit engelledi -> {}", msg);
            throw new IllegalStateException(msg, ex);
        }
    }

    public List<String> updateMinimumStock(Integer stockId, Integer minimumStock) {
        try {
            List<String> notices = jdbcTemplate.execute((ConnectionCallback<List<String>>) conn -> {
                conn.clearWarnings();
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE stocks SET minimum_stock = ?, updated_at = CURRENT_TIMESTAMP WHERE stock_id = ?")) {
                    ps.setInt(1, minimumStock);
                    ps.setInt(2, stockId);
                    ps.executeUpdate();
                    return collectWarnings(ps, conn);
                }
            });
            logNotices("MİNİMUM STOK GÜNCELLEME", notices);
            return notices != null ? notices : List.of();
        } catch (DataAccessException ex) {
            String msg = extractPgMessage(ex);
            log.warn("Minimum stok güncelleme hatası -> {}", msg);
            throw new IllegalStateException(msg, ex);
        }
    }

    private List<String> collectWarnings(PreparedStatement ps, java.sql.Connection conn) throws java.sql.SQLException {
        Set<String> messages = new LinkedHashSet<>();
        SQLWarning w = ps.getWarnings();
        while (w != null) {
            if (w.getMessage() != null && !w.getMessage().isBlank()) {
                messages.add(w.getMessage().trim());
            }
            w = w.getNextWarning();
        }
        SQLWarning cw = conn.getWarnings();
        while (cw != null) {
            if (cw.getMessage() != null && !cw.getMessage().isBlank()) {
                messages.add(cw.getMessage().trim());
            }
            cw = cw.getNextWarning();
        }
        return new ArrayList<>(messages);
    }

    private void logNotices(String operation, List<String> notices) {
        if (notices == null || notices.isEmpty()) {
            return;
        }
        log.info("========== POSTGRESQL VERİTABANI LOGU ({}) ==========", operation);
        for (String notice : notices) {
            log.info("  >> {}", notice);
        }
        log.info("============================================================");
    }

    private String extractPgMessage(DataAccessException ex) {
        Throwable root = ex.getMostSpecificCause();
        if (root != null && root.getMessage() != null) {
            String msg = root.getMessage();
            int whereIdx = msg.indexOf("Where:");
            if (whereIdx > 0) {
                msg = msg.substring(0, whereIdx);
            }
            return msg.replace("ERROR:", "").trim();
        }
        return "Stok işlemi sırasında veritabanı hatası oluştu.";
    }
}
