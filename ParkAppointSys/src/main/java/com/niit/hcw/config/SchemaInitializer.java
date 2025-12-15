package com.niit.hcw.config;

import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@Component
public class SchemaInitializer {
    @Autowired
    private DataSource dataSource;

    @PostConstruct
    public void init() {
        try (Connection conn = dataSource.getConnection()) {
            boolean exists = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'operator_id'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        exists = rs.getInt(1) > 0;
                    }
                }
            }
            if (!exists) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN operator_id BIGINT UNSIGNED NULL");
                }
            }
            boolean tableExists = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'operator_parking_lots'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tableExists = rs.getInt(1) > 0;
                    }
                }
            }
            if (!tableExists) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("CREATE TABLE IF NOT EXISTS operator_parking_lots (" +
                            "id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT," +
                            "operator_id BIGINT UNSIGNED NOT NULL," +
                            "lot_id BIGINT UNSIGNED NOT NULL," +
                            "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                            "UNIQUE KEY uk_op_lot (operator_id, lot_id)," +
                            "KEY idx_op_id (operator_id)," +
                            "KEY idx_lot_id (lot_id)" +
                            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
                }
            }
        } catch (Exception ignored) {}
    }
}
