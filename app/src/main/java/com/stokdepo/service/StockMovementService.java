package com.stokdepo.service;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Types;

@Service
public class StockMovementService {

    private final JdbcTemplate jdbcTemplate;

    public StockMovementService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void recordStockEntry(Integer productId, Integer warehouseId, Integer userId,
                                 Integer supplierId, Integer quantity, String note) {
        try {
            jdbcTemplate.update(
                "CALL sp_stock_entry(?, ?, ?, ?, ?, ?)",
                new Object[]{productId, warehouseId, userId, supplierId, quantity, note},
                new int[]{Types.INTEGER, Types.INTEGER, Types.INTEGER, Types.INTEGER, Types.INTEGER, Types.VARCHAR}
            );
        } catch (DataAccessException ex) {
            throw new IllegalStateException(extractPgMessage(ex), ex);
        }
    }

    public void recordStockExit(Integer productId, Integer warehouseId, Integer userId,
                                Integer quantity, String note) {
        try {
            jdbcTemplate.update(
                "CALL sp_stock_exit(?, ?, ?, ?, ?)",
                new Object[]{productId, warehouseId, userId, quantity, note},
                new int[]{Types.INTEGER, Types.INTEGER, Types.INTEGER, Types.INTEGER, Types.VARCHAR}
            );
        } catch (DataAccessException ex) {
            throw new IllegalStateException(extractPgMessage(ex), ex);
        }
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
