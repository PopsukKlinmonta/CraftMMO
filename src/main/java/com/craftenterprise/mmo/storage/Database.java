package com.craftenterprise.mmo.storage;

import com.craftenterprise.mmo.core.ServiceRegistry;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database implements ServiceRegistry.Service {

    private final Plugin plugin;
    private HikariDataSource ds;

    public Database(Plugin plugin) { this.plugin = plugin; }

    public void init() throws SQLException {
        File dataDir = plugin.getDataFolder();
        if (!dataDir.exists() && !dataDir.mkdirs()) {
            throw new SQLException("Cannot create plugin data folder.");
        }
        String fileName = plugin.getConfig().getString("storage.file", "data.db");
        File dbFile = new File(dataDir, fileName);
        int pool = plugin.getConfig().getInt("storage.pool-size", 6);

        // Load the SQLite JDBC driver (provided via Paper library-loader)
        try { Class.forName("org.sqlite.JDBC"); }
        catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found.", e);
        }

        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        hc.setMaximumPoolSize(pool);
        hc.setMinimumIdle(1);
        hc.setPoolName("CraftMMO-Pool");
        hc.setConnectionTestQuery("SELECT 1");
        // SQLite likes a single writer; make Hikari forgiving of busy timeouts.
        hc.addDataSourceProperty("journal_mode", "WAL");
        hc.addDataSourceProperty("busy_timeout", "5000");
        hc.addDataSourceProperty("foreign_keys", "true");

        this.ds = new HikariDataSource(hc);

        applyPragmas();
        Schema.apply(this);
        plugin.getLogger().info("Database ready (sqlite: " + dbFile.getName() + ", pool=" + pool + ").");
    }

    private void applyPragmas() throws SQLException {
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            s.execute("PRAGMA journal_mode=WAL");
            s.execute("PRAGMA synchronous=NORMAL");
            s.execute("PRAGMA foreign_keys=ON");
        }
    }

    public Connection conn() throws SQLException { return ds.getConnection(); }

    @Override public void stop() {
        if (ds != null && !ds.isClosed()) ds.close();
    }
}
