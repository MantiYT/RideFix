package ru.mantiyt.ridefix.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ru.mantiyt.ridefix.RideFix;

import java.sql.*;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {

    private final RideFix plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(RideFix plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:sqlite:" + plugin.getDataFolder() + "/slots.db");
            config.setConnectionTestQuery("SELECT 1");
            config.setMaxLifetime(600000);
            config.setIdleTimeout(300000);
            config.setMinimumIdle(1);
            config.setMaximumPoolSize(10);
            config.setPoolName("FunExtraRepairPool");

            dataSource = new HikariDataSource(config);
            createTable();
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
        }
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS player_slots (" +
                "uuid VARCHAR(36) PRIMARY KEY," +
                "purchased_slots INTEGER DEFAULT 0" +
                ")";
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create table: " + e.getMessage());
        }
    }

    public CompletableFuture<Integer> getPurchasedSlots(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT purchased_slots FROM player_slots WHERE uuid = ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("purchased_slots");
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to get purchased slots: " + e.getMessage());
            }
            return 0;
        });
    }

    public CompletableFuture<Void> setPurchasedSlots(UUID uuid, int slots) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO player_slots (uuid, purchased_slots) VALUES (?, ?) ON CONFLICT(uuid) DO UPDATE SET purchased_slots = ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                stmt.setInt(2, slots);
                stmt.setInt(3, slots);
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to set purchased slots: " + e.getMessage());
            }
        });
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}